
package com.proyecto.saludBucal.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.saludBucal.service.HistorialPdfService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/historiales")
@RequiredArgsConstructor
public class HistorialPdfController {

    private final HistorialPdfService historialPdfService;

    @PreAuthorize("hasRole('ODONTOLOGO')")
    @GetMapping("/{pacienteId}/pdf")
    public ResponseEntity<byte[]> descargarHistorial(
            @PathVariable Integer pacienteId) {
        byte[] pdf = historialPdfService.generarHistorialPdf(pacienteId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=historial_paciente_" + pacienteId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
