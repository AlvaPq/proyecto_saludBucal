
package com.proyecto.saludBucal.impl;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.proyecto.saludBucal.dto.request.RegistroOdontogramaRequest;
import com.proyecto.saludBucal.dto.response.RegistroOdontogramaResponse;
import com.proyecto.saludBucal.entity.Atencion;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.RegistroOdontograma;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.mapper.RegistroOdontogramaMapper;
import com.proyecto.saludBucal.repository.AtencionRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;
import com.proyecto.saludBucal.repository.RegistroOdontogramaRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.RegistroOdontogramaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistroOdontogramaServiceImpl
        implements RegistroOdontogramaService {

    private final RegistroOdontogramaRepository registroRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AtencionRepository atencionRepository;
    private final RegistroOdontogramaMapper mapper;

    private static final Set<Integer> PIEZAS_VALIDAS = Set.of(
            11, 12, 13, 14, 15, 16, 17, 18,
            21, 22, 23, 24, 25, 26, 27, 28,
            31, 32, 33, 34, 35, 36, 37, 38,
            41, 42, 43, 44, 45, 46, 47, 48,
            51, 52, 53, 54, 55,
            61, 62, 63, 64, 65,
            71, 72, 73, 74, 75,
            81, 82, 83, 84, 85
    );

    private Usuario obtenerOdontologoAutenticado() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
        if (usuario.getRol() != Rol.ODONTOLOGO
                || usuario.getOdontologo() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo un odontologo autorizado puede realizar esta operacion");
        }
        return usuario;
    }

    @Override
    @Transactional
    public RegistroOdontogramaResponse registrar(
            RegistroOdontogramaRequest request) {

        Usuario usuario = obtenerOdontologoAutenticado();
        Odontologo odontologo = usuario.getOdontologo();
        if (!PIEZAS_VALIDAS.contains(request.getNumeroPieza())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El numero de pieza dental no es valido");
        }
        Paciente paciente = pacienteRepository
                .findById(request.getPacienteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Paciente no encontrado"));
        RegistroOdontograma registro = mapper.toEntity(request);
        registro.setPaciente(paciente);
        registro.setOdontologo(odontologo);

        if (request.getAtencionId() != null) {
            Atencion atencion = atencionRepository
                    .findById(request.getAtencionId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Atencion no encontrada"));
            if (!atencion.getPaciente().getId().equals(paciente.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La atencion no pertenece al paciente indicado");
            }
            if (atencion.getOdontologo() == null
                    || !atencion.getOdontologo().getId()
                            .equals(odontologo.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "La atencion no pertenece al odontologo autenticado");
            }

            registro.setAtencion(atencion);
        }

        RegistroOdontograma guardado =
                registroRepository.save(registro);
        return mapper.toResponse(guardado);
    }


@Override
@Transactional(readOnly = true)
public List<RegistroOdontogramaResponse> listarPorPaciente(
        Integer pacienteId) {
    Usuario usuario = obtenerOdontologoAutenticado();
    if (!pacienteRepository.existsById(pacienteId)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Paciente no encontrado");
    }
    return registroRepository
            .findByPaciente_IdAndOdontologo_IdOrderByFechaDescIdDesc(
                    pacienteId, usuario.getOdontologo().getId())
            .stream()
            .map(mapper::toResponse)
            .toList();
}



@Override
@Transactional(readOnly = true)
public List<RegistroOdontogramaResponse> listarEvolucionPieza(
        Integer pacienteId, Integer numeroPieza) {

    Usuario usuario = obtenerOdontologoAutenticado();
    if (!PIEZAS_VALIDAS.contains(numeroPieza)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El numero de pieza dental no es valido");
    }
    if (!pacienteRepository.existsById(pacienteId)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Paciente no encontrado");
    }
    return registroRepository
            .findByPaciente_IdAndNumeroPiezaAndOdontologo_IdOrderByFechaDescIdDesc(
                    pacienteId,
                    numeroPieza,
                    usuario.getOdontologo().getId())
            .stream()
            .map(mapper::toResponse)
            .toList();
}

}
