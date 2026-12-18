package com.proyecto.saludBucal.mapper;
import org.springframework.stereotype.Component;
import com.proyecto.saludBucal.dto.response.NotificacionResponse;
import com.proyecto.saludBucal.entity.Notificacion;

@Component
public class NotificacionMapper {

    public NotificacionResponse toResponse(Notificacion notificacion) {
        return NotificacionResponse.builder()
                .id(notificacion.getId())
                .mensaje(notificacion.getMensaje())
                .fechaCreacion(notificacion.getFechaCreacion())
                .fechaEnvio(notificacion.getFechaEnvio())
                .leida(notificacion.getLeida())
                .citaId(notificacion.getCita().getId())
                .build();
    }
}
