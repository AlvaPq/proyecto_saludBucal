
package com.proyecto.saludBucal.dto.response;

import java.time.LocalDate;

import com.proyecto.saludBucal.entity.EstadoDental;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroOdontogramaResponse {

    private Integer id;
    private Integer numeroPieza;
    private EstadoDental estado;
    private String observacion;
    private LocalDate fecha;
    private Integer pacienteId;
    private String pacienteNombre;
    private Integer odontologoId;
    private Integer atencionId;
}
