package com.proyecto.saludBucal.service;
import java.util.List;
import java.util.Optional;

import com.proyecto.saludBucal.dto.response.NotificacionResponse;
import com.proyecto.saludBucal.entity.Notificacion;

public interface NotificacionService {
    List<NotificacionResponse> listarMisNotificaciones();
    List<NotificacionResponse> listarMisNotificacionesNoLeidas();
    NotificacionResponse marcarComoLeida(Integer notificacionId);

}
