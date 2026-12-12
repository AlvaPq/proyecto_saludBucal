package com.proyecto.saludBucal.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.proyecto.saludBucal.dto.request.OdontologoRequest;
import com.proyecto.saludBucal.dto.response.OdontologoResponse;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.exception.OdontologoDniDuplicadoException;
import com.proyecto.saludBucal.exception.OdontologoNoEncontradoException;
import com.proyecto.saludBucal.mapper.OdontologoMapper;
import com.proyecto.saludBucal.repository.OdontologoRepository;

@ExtendWith(MockitoExtension.class)
class OdontologoServiceImplTest {

    @Mock
    private OdontologoRepository odontologoRepository;
    @Mock
    private OdontologoMapper odontologoMapper;

    @InjectMocks
    private OdontologoServiceImpl odontologoService;

    @Test
    void actualizarOdontologo_DebeActualizarDatosCorrectamente() {
        Odontologo existente = Odontologo.builder()
                .id(1)
                .dni("10293847")
                .nombres("Carlos")
                .apellidos("Mendoza")
                .build();

        OdontologoRequest request = OdontologoRequest.builder()
                .dni("10293847")
                .nombres("Carlos Alberto")
                .apellidos("Mendoza Vargas")
                .build();

        OdontologoResponse esperado = OdontologoResponse.builder()
                .id(1)
                .dni("10293847")
                .nombres("Carlos Alberto")
                .apellidos("Mendoza Vargas")
                .build();

        when(odontologoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(odontologoRepository.existsByDniAndIdNot("10293847", 1)).thenReturn(false);
        when(odontologoRepository.save(existente)).thenReturn(existente);
        when(odontologoMapper.toResponse(existente)).thenReturn(esperado);

        OdontologoResponse resultado = odontologoService.actualizarOdontologo(1, request);

        assertNotNull(resultado);
        assertEquals("Carlos Alberto", resultado.getNombres());
        assertEquals("Mendoza Vargas", resultado.getApellidos());
        verify(odontologoMapper).actualizarDesdeRequest(request, existente);
        verify(odontologoRepository).save(existente);
    }

    @Test
    void actualizarOdontologo_DebeLanzarExcepcionSiDniPerteneceAOtro() {
        Odontologo existente = Odontologo.builder().id(1).dni("10293847").build();
        OdontologoRequest request = OdontologoRequest.builder()
                .dni("48596071")
                .nombres("Carlos")
                .apellidos("Mendoza")
                .build();

        when(odontologoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(odontologoRepository.existsByDniAndIdNot("48596071", 1)).thenReturn(true);

        assertThrows(OdontologoDniDuplicadoException.class,
                () -> odontologoService.actualizarOdontologo(1, request));

        verify(odontologoRepository, never()).save(any());
    }

    @Test
    void actualizarOdontologo_DebeLanzarExcepcionSiNoExiste() {
        OdontologoRequest request = OdontologoRequest.builder()
                .dni("10293847")
                .nombres("Carlos")
                .apellidos("Mendoza")
                .build();

        when(odontologoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(OdontologoNoEncontradoException.class,
                () -> odontologoService.actualizarOdontologo(99, request));
    }
}
