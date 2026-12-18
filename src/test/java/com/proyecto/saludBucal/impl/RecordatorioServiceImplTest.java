
package com.proyecto.saludBucal.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Notificacion;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.NotificacionRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class RecordatorioServiceImplTest {
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private NotificacionRepository notificacionRepository;
    @InjectMocks
    private RecordatorioServiceImpl recordatorioService;
    private Cita crearCitaProxima() {
        LocalDateTime fechaHora = LocalDateTime.now().plusHours(23);
        Paciente paciente = new Paciente();
        paciente.setId(1);
        Cita cita = new Cita();
        cita.setId(10);
        cita.setFecha(fechaHora.toLocalDate());
        cita.setHora(fechaHora.toLocalTime());
        cita.setEstado(EstadoCita.PROGRAMADA);
        cita.setPaciente(paciente);
        return cita;
    }

    private Usuario crearUsuarioActivo() {
        Usuario usuario = new Usuario();
        usuario.setId(5);
        usuario.setActivo(true);
        usuario.setRecibirRecordatorios(true);
        return usuario;
    }

    @Test
    void generarRecordatorios_DebeGuardarNotificacionCorrectamente() {
        Cita cita = crearCitaProxima();
        Usuario usuario = crearUsuarioActivo();
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        when(notificacionRepository.existsByCita_Id(10))
                .thenReturn(false);
        when(usuarioRepository.findByPaciente_Id(1))
                .thenReturn(Optional.of(usuario));
        recordatorioService.generarRecordatorios();
        ArgumentCaptor<Notificacion> captor =
                ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionRepository).save(captor.capture());
        Notificacion guardada = captor.getValue();
        assertEquals(usuario, guardada.getUsuario());
        assertEquals(cita, guardada.getCita());
        assertEquals(false, guardada.getLeida());
    }

    @Test
    void generarRecordatorios_NoDebeDuplicarNotificacion() {
        Cita cita = crearCitaProxima();
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        when(notificacionRepository.existsByCita_Id(10))
                .thenReturn(true);
        recordatorioService.generarRecordatorios();
        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void generarRecordatorios_NoDebeEnviarSiPreferenciaEstaDesactivada() {
        Cita cita = crearCitaProxima();
        Usuario usuario = crearUsuarioActivo();
        usuario.setRecibirRecordatorios(false);
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        when(notificacionRepository.existsByCita_Id(10))
                .thenReturn(false);
        when(usuarioRepository.findByPaciente_Id(1))
                .thenReturn(Optional.of(usuario));
        recordatorioService.generarRecordatorios();
        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }

    @Test
    void generarRecordatorios_NoDebeEnviarSiPacienteNoTieneUsuario() {
        Cita cita = crearCitaProxima();
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        when(notificacionRepository.existsByCita_Id(10))
                .thenReturn(false);
        when(usuarioRepository.findByPaciente_Id(1))
                .thenReturn(Optional.empty());
        recordatorioService.generarRecordatorios();
        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }
    

    @Test
    void generarRecordatorios_NoDebeEnviarSiUsuarioEstaInactivo() {
        Cita cita = crearCitaProxima();
        Usuario usuario = crearUsuarioActivo();
        usuario.setActivo(false);
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        when(notificacionRepository.existsByCita_Id(10))
                .thenReturn(false);
        when(usuarioRepository.findByPaciente_Id(1))
                .thenReturn(Optional.of(usuario));
        recordatorioService.generarRecordatorios();
        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }

    @Test
    void generarRecordatorios_NoDebeEnviarAntesDeLas24HorasPrevias() {
        Cita cita = new Cita();
        cita.setId(11);
        cita.setFecha(LocalDate.now().plusDays(3));
        cita.setHora(java.time.LocalTime.of(10, 0));
        cita.setEstado(EstadoCita.PROGRAMADA);
        when(citaRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraAsc(
                        eq(EstadoCita.PROGRAMADA), any(LocalDate.class)))
                .thenReturn(List.of(cita));
        recordatorioService.generarRecordatorios();
        verifyNoInteractions(usuarioRepository);
        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }
}
