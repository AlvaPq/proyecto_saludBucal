package com.proyecto.saludBucal.controller;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.proyecto.saludBucal.dto.request.RegistroOdontogramaRequest;
import com.proyecto.saludBucal.dto.response.RegistroOdontogramaResponse;
import com.proyecto.saludBucal.service.RegistroOdontogramaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/odontogramas")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ODONTOLOGO')")
public class RegistroOdontogramaController {

    private final RegistroOdontogramaService odontogramaService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroOdontogramaResponse registrar(
            @Valid @RequestBody RegistroOdontogramaRequest request) {
        return odontogramaService.registrar(request);
    }
    @GetMapping("/paciente/{pacienteId}")
    public List<RegistroOdontogramaResponse> listarPorPaciente(
            @PathVariable Integer pacienteId) {
        return odontogramaService.listarPorPaciente(pacienteId);
    }

    @GetMapping("/paciente/{pacienteId}/pieza/{numeroPieza}")
    public List<RegistroOdontogramaResponse> listarEvolucionPieza(
            @PathVariable Integer pacienteId,
            @PathVariable Integer numeroPieza) {
        return odontogramaService.listarEvolucionPieza(
                pacienteId, numeroPieza);
    }
}
