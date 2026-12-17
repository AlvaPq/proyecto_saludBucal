
package com.proyecto.saludBucal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import com.proyecto.saludBucal.dto.response.NotificacionResponse;
import com.proyecto.saludBucal.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PACIENTE')")
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public ResponseEntity<List<NotificacionResponse>> listarMisNotificaciones() {
        return ResponseEntity.ok(notificacionService.listarMisNotificaciones()
        );
    }

    @GetMapping("/no-leidas")
    public ResponseEntity<List<NotificacionResponse>> listarMisNotificacionesNoLeidas() {
        return ResponseEntity.ok(notificacionService.listarMisNotificacionesNoLeidas()
        );
    }

    @PatchMapping("/{id}/leer")
    public ResponseEntity<NotificacionResponse> marcarComoLeida( @PathVariable Integer id) {
        return ResponseEntity.ok(notificacionService.marcarComoLeida(id)
        );
    }
    }
