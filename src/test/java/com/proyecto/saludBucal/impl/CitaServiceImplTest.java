package com.proyecto.saludBucal.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import com.proyecto.saludBucal.dto.request.CitaRequest;
import com.proyecto.saludBucal.dto.response.CitaResponse;
import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.exception.EstadoCitaInvalidoException;
import com.proyecto.saludBucal.exception.HorarioOcupadoException;
import com.proyecto.saludBucal.mapper.CitaMapper;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.OdontologoRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private OdontologoRepository odontologoRepository;
    @Mock
    private CitaMapper citaMapper;

    @InjectMocks
    private CitaServiceImpl citaService;

    @Test
    void atenderCita_DebeCambiarEstadoDeProgramadaAAtendida() {
        Cita cita = Cita.builder()
                .id(1)
                .estado(EstadoCita.PROGRAMADA)
                .build();

        CitaResponse respuesta = CitaResponse.builder()
                .id(1)
                .estado(EstadoCita.ATENDIDA)
                .build();

        when(citaRepository.findById(1)).thenReturn(Optional.of(cita));
        when(citaRepository.save(cita)).thenReturn(cita);
        when(citaMapper.toResponse(cita)).thenReturn(respuesta);

        CitaResponse resultado = citaService.atenderCita(1);

        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        assertEquals(EstadoCita.ATENDIDA, resultado.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void atenderCita_SiEstaCancelada_DebeLanzarEstadoCitaInvalido() {
        Cita cita = Cita.builder()
                .id(1)
                .estado(EstadoCita.CANCELADA)
                .build();

        when(citaRepository.findById(1)).thenReturn(Optional.of(cita));

        assertThrows(EstadoCitaInvalidoException.class,
                () -> citaService.atenderCita(1));

        verify(citaRepository, never()).save(any());
    }

    @Test
    void registrarCita_SiOdontologoOcupado_DebeLanzarHorarioOcupado() {
        LocalDate fecha = LocalDate.now().plusDays(1);
        LocalTime hora = LocalTime.of(10, 0);

        CitaRequest request = CitaRequest.builder()
                .pacienteId(1)
                .odontologoId(2)
                .fecha(fecha)
                .hora(hora)
                .build();

        when(pacienteRepository.findById(1)).thenReturn(Optional.of(Paciente.builder().id(1).build()));
        when(odontologoRepository.findById(2)).thenReturn(Optional.of(Odontologo.builder().id(2).build()));
        when(citaRepository.existsByOdontologo_IdAndFechaAndHoraAndEstadoNot(
                2, fecha, hora, EstadoCita.CANCELADA)).thenReturn(true);

        assertThrows(HorarioOcupadoException.class,
                () -> citaService.registrarCita(request));

        verify(citaRepository, never()).save(any());
    }
}
