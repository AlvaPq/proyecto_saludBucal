
package com.proyecto.saludBucal.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.saludBucal.dto.request.RegistroOdontogramaRequest;
import com.proyecto.saludBucal.dto.response.RegistroOdontogramaResponse;
import com.proyecto.saludBucal.entity.RegistroOdontograma;

@Component
public class RegistroOdontogramaMapper {

    public RegistroOdontograma toEntity(
            RegistroOdontogramaRequest request) {
        return RegistroOdontograma.builder()
                .numeroPieza(request.getNumeroPieza())
                .estado(request.getEstado())
                .observacion(request.getObservacion())
                .fecha(request.getFecha())
                .build();
    }

    public RegistroOdontogramaResponse toResponse(
            RegistroOdontograma registro) {
        return RegistroOdontogramaResponse.builder()
                .id(registro.getId())
                .numeroPieza(registro.getNumeroPieza())
                .estado(registro.getEstado())
                .observacion(registro.getObservacion())
                .fecha(registro.getFecha())
                .pacienteId(registro.getPaciente().getId())
                .pacienteNombre(
                        registro.getPaciente().getNombre() + " "
                        + registro.getPaciente().getApellidos())
                .odontologoId(registro.getOdontologo().getId())
                .atencionId(
                        registro.getAtencion() != null
                        ? registro.getAtencion().getId()
                        : null)
                .build();
    }
}
