
package com.proyecto.saludBucal.dto.request;

import java.time.LocalDate;

import com.proyecto.saludBucal.entity.EstadoDental;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroOdontogramaRequest {

    @NotNull(message = "El ID del paciente es obligatorio")
    private Integer pacienteId;
    @NotNull(message = "El numero de pieza es obligatorio")
    @Min(value = 11, message = "Numero de pieza invalido")
    @Max(value = 85, message = "Numero de pieza invalido")
    private Integer numeroPieza;
    @NotNull(message = "El estado dental es obligatorio")
    private EstadoDental estado;
    @Size(max = 1000, message = "La observacion no puede superar 1000 caracteres")
    private String observacion;
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;
    private Integer atencionId;
}
