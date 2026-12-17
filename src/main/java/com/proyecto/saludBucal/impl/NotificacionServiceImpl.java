
package com.proyecto.saludBucal.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

import com.proyecto.saludBucal.dto.response.NotificacionResponse;
import com.proyecto.saludBucal.entity.Notificacion;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.mapper.NotificacionMapper;
import com.proyecto.saludBucal.repository.NotificacionRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.NotificacionService;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionMapper notificacionMapper;

    private Usuario obtenerPacienteAutenticado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (usuario.getRol() != Rol.PACIENTE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo los pacientes pueden consultar sus notificaciones");
        }
        return usuario;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponse> listarMisNotificaciones() {
        Usuario usuario = obtenerPacienteAutenticado();
        return notificacionRepository
                .findByUsuario_IdOrderByFechaCreacionDesc(usuario.getId())
                .stream()
                .map(notificacionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponse> listarMisNotificacionesNoLeidas() {
        Usuario usuario = obtenerPacienteAutenticado();
        return notificacionRepository
                .findByUsuario_IdAndLeidaFalseOrderByFechaCreacionDesc(usuario.getId())
                .stream()
                .map(notificacionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public NotificacionResponse marcarComoLeida(Integer notificacionId) {
        Usuario usuario = obtenerPacienteAutenticado();
        Notificacion notificacion = notificacionRepository
                .findByIdAndUsuario_Id(notificacionId, usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notificación no encontrada"));
        notificacion.setLeida(true);
        Notificacion actualizada = notificacionRepository.save(notificacion);
        return notificacionMapper.toResponse(actualizada);
    }
}
