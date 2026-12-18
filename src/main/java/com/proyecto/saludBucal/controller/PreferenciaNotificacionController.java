
package com.proyecto.saludBucal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.proyecto.saludBucal.dto.request.PreferenciaNotificacionRequest;
import com.proyecto.saludBucal.service.UsuarioService;

@RestController
@RequestMapping("/api/preferencias")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PACIENTE')")
public class PreferenciaNotificacionController {

    private final UsuarioService usuarioService;

    @PatchMapping("/recordatorios")
    public ResponseEntity<Void> actualizarPreferencia(@Valid @RequestBody 
    		PreferenciaNotificacionRequest request) {
        usuarioService.actualizarPreferenciaRecordatorios(
                request.getRecibirRecordatorios()
        );
        return ResponseEntity.noContent().build();
    }
}
