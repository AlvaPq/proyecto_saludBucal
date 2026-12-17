package com.proyecto.saludBucal.impl;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.proyecto.saludBucal.dto.request.AtencionRequest;
import com.proyecto.saludBucal.dto.response.AtencionResponse;
import com.proyecto.saludBucal.entity.Atencion;
import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.exception.CitaNoEncontradaException;
import com.proyecto.saludBucal.exception.EstadoCitaInvalidoException;
import com.proyecto.saludBucal.exception.PacienteNoEncontradoException;
import com.proyecto.saludBucal.mapper.AtencionMapper;
import com.proyecto.saludBucal.repository.AtencionRepository;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.AtencionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
@Transactional
public class AtencionServiceImpl implements AtencionService {

    private final AtencionRepository atencionRepository;
    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;
    private final AtencionMapper atencionMapper;
    private final UsuarioRepository usuarioRepository;

    @Override
    public AtencionResponse registrarAtencion(AtencionRequest request) {
    	Authentication authentication =
    	        SecurityContextHolder.getContext().getAuthentication();

    	Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
    	        .orElseThrow(() -> new ResponseStatusException(
    	                HttpStatus.NOT_FOUND, "Usuario no encontrado"));

    	if (usuario.getRol() != Rol.ODONTOLOGO || usuario.getOdontologo() == null) {
    	    throw new ResponseStatusException(
    	            HttpStatus.FORBIDDEN,
    	            "El usuario no tiene un odontólogo asociado");
    	}
        Paciente paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new PacienteNoEncontradoException(
                        "No se encontró el paciente con ID: " + request.getPacienteId()));

        Cita cita = null;
        if (request.getCitaId() != null) {
            cita = citaRepository.findById(request.getCitaId())
                    .orElseThrow(() -> new CitaNoEncontradaException(
                            "No se encontró la cita con ID: " + request.getCitaId()));
            if (cita.getEstado() != EstadoCita.PROGRAMADA) {
                throw new EstadoCitaInvalidoException(
                        "Solo se pueden atender citas en estado PROGRAMADA");
            }
            if (!cita.getPaciente().getId().equals(paciente.getId())) {
                throw new EstadoCitaInvalidoException(
                        "La cita seleccionada no pertenece al paciente indicado");
            }
            if (!cita.getOdontologo().getId().equals(usuario.getOdontologo().getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "La cita no pertenece al odontólogo autenticado");
            }
            cita.setEstado(EstadoCita.ATENDIDA);
            citaRepository.save(cita);
        }

        Atencion atencion = atencionMapper.toEntity(request);
        atencion.setPaciente(paciente);
        atencion.setCita(cita);
        atencion.setOdontologo(usuario.getOdontologo());
        Atencion atencionGuardada = atencionRepository.save(atencion);
        return atencionMapper.toResponse(atencionGuardada);
    }
    @Override
    @Transactional(readOnly = true)
    public List<AtencionResponse> consultarHistorialPorDni(String dni) {
        Paciente paciente = pacienteRepository.findByDni(dni)
                .orElseThrow(() -> new PacienteNoEncontradoException(
                        "No se encontró un paciente con DNI: " + dni));
        return atencionRepository
                .findByPaciente_IdOrderByFechaDescIdDesc(paciente.getId())
                .stream()
                .map(atencionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AtencionResponse> consultarHistorialPorNombre(String nombre) {
        List<Paciente> pacientes = pacienteRepository.buscarPorNombre(nombre);
        if (pacientes.isEmpty()) {
            throw new PacienteNoEncontradoException(
                    "No se encontraron pacientes con el nombre: " + nombre); }
        return pacientes.stream()
                .flatMap(paciente -> atencionRepository
                        .findByPaciente_IdOrderByFechaDescIdDesc(paciente.getId())
                        .stream())
                .map(atencionMapper::toResponse)
                .sorted(Comparator
                        .comparing(AtencionResponse::getFecha)
                        .reversed()
                        .thenComparing(AtencionResponse::getId, Comparator.reverseOrder()))
                .toList();
    }
}