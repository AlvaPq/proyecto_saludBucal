package com.proyecto.saludBucal.dto.response;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacionResponse {
    private Integer id;
    private String mensaje;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaEnvio;
    private Boolean leida;
    private Integer citaId;
}
