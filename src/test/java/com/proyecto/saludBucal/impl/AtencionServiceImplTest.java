package com.proyecto.saludBucal.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.dto.request.AtencionRequest;
import com.proyecto.saludBucal.dto.response.AtencionResponse;
import com.proyecto.saludBucal.entity.Atencion;
import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.exception.CitaNoEncontradaException;
import com.proyecto.saludBucal.exception.EstadoCitaInvalidoException;
import com.proyecto.saludBucal.mapper.AtencionMapper;
import com.proyecto.saludBucal.repository.AtencionRepository;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;

@ExtendWith(MockitoExtension.class)
class AtencionServiceImplTest {
	@Mock
	private UsuarioRepository usuarioRepository;
    @Mock
    private AtencionRepository atencionRepository;
    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private AtencionMapper atencionMapper;

    @InjectMocks
    private AtencionServiceImpl atencionService;

    @Test
    void registrarAtencion_ConCitaProgramada_DebeMarcarCitaComoAtendidaYGuardar() {
        Paciente paciente = Paciente.builder()
                .id(1)
                .dni("72819345")
                .nombre("Luciana")
                .apellidos("Ramos Paredes")
                .edad(28)
                .build();

        Cita cita = Cita.builder()
                .id(10)
                .fecha(LocalDate.now())
                .hora(LocalTime.of(10, 0))
                .estado(EstadoCita.PROGRAMADA)
                .paciente(paciente)
                .odontologo(Odontologo.builder().id(1).build())
                .build();

        AtencionRequest request = AtencionRequest.builder()
                .pacienteId(1)
                .citaId(10)
                .fecha(LocalDate.now())
                .diagnostico("Caries superficial")
                .tratamiento("Restauración con resina")
                .build();

        Atencion entidad = Atencion.builder()
                .fecha(request.getFecha())
                .diagnostico(request.getDiagnostico())
                .tratamiento(request.getTratamiento())
                .build();

        Atencion guardada = Atencion.builder()
                .id(5)
                .fecha(request.getFecha())
                .diagnostico(request.getDiagnostico())
                .tratamiento(request.getTratamiento())
                .paciente(paciente)
                .build();

        AtencionResponse respuestaEsperada = AtencionResponse.builder()
                .id(5)
                .pacienteId(1)
                .pacienteDni("72819345")
                .pacienteNombre("Luciana Ramos Paredes")
                .fecha(request.getFecha())
                .diagnostico("Caries superficial")
                .tratamiento("Restauración con resina")
                .build();

        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(citaRepository.findById(10)).thenReturn(Optional.of(cita));
        when(atencionMapper.toEntity(request)).thenReturn(entidad);
        when(atencionRepository.save(entidad)).thenReturn(guardada);
        when(atencionMapper.toResponse(guardada)).thenReturn(respuestaEsperada);

        AtencionResponse resultado = atencionService.registrarAtencion(request);

        assertNotNull(resultado);
        assertEquals(5, resultado.getId());
        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        verify(citaRepository).save(cita);
        verify(atencionRepository).save(entidad);
    }

    @Test
    void registrarAtencion_ConCitaInexistente_DebeLanzarCitaNoEncontrada() {
        Paciente paciente = Paciente.builder().id(1).build();
        AtencionRequest request = AtencionRequest.builder()
                .pacienteId(1)
                .citaId(999)
                .fecha(LocalDate.now())
                .diagnostico("Diagnóstico")
                .tratamiento("Tratamiento")
                .build();

        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(citaRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(CitaNoEncontradaException.class,
                () -> atencionService.registrarAtencion(request));

        verify(atencionRepository, never()).save(any());
    }

    @Test
    void registrarAtencion_ConCitaCancelada_DebeLanzarEstadoCitaInvalido() {
        Paciente paciente = Paciente.builder().id(1).build();
        Cita cita = Cita.builder()
                .id(10)
                .estado(EstadoCita.CANCELADA)
                .paciente(paciente)
                .odontologo(Odontologo.builder().id(1).build())
                .build();

        AtencionRequest request = AtencionRequest.builder()
                .pacienteId(1)
                .citaId(10)
                .fecha(LocalDate.now())
                .diagnostico("Diagnóstico")
                .tratamiento("Tratamiento")
                .build();

        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(citaRepository.findById(10)).thenReturn(Optional.of(cita));

        assertThrows(EstadoCitaInvalidoException.class,
                () -> atencionService.registrarAtencion(request));

        verify(citaRepository, never()).save(any());
        verify(atencionRepository, never()).save(any());
    }

    @Test
    void registrarAtencion_ConCitaDeOtroPaciente_DebeLanzarEstadoCitaInvalido() {
        Paciente paciente = Paciente.builder().id(1).build();
        Paciente otroPaciente = Paciente.builder().id(2).build();
        Cita cita = Cita.builder()
                .id(10)
                .estado(EstadoCita.PROGRAMADA)
                .paciente(otroPaciente)
                .odontologo(Odontologo.builder().id(1).build())
                .build();

        AtencionRequest request = AtencionRequest.builder()
                .pacienteId(1)
                .citaId(10)
                .fecha(LocalDate.now())
                .diagnostico("Diagnóstico")
                .tratamiento("Tratamiento")
                .build();

        when(pacienteRepository.findById(1)).thenReturn(Optional.of(paciente));
        when(citaRepository.findById(10)).thenReturn(Optional.of(cita));

        assertThrows(EstadoCitaInvalidoException.class,
                () -> atencionService.registrarAtencion(request));

        verify(atencionRepository, never()).save(any());
   
    }

    @org.junit.jupiter.api.BeforeEach
    void configurarUsuarioAutenticado() {
        Odontologo odontologo = Odontologo.builder()
                .id(1)
                .build();
        Usuario usuario = Usuario.builder()
                .username("odontologo")
                .rol(Rol.ODONTOLOGO)
                .odontologo(odontologo)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("odontologo", null));
        when(usuarioRepository.findByUsername("odontologo"))
                .thenReturn(Optional.of(usuario));
    }

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }}
