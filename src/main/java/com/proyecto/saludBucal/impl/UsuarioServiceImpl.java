
package com.proyecto.saludBucal.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import com.proyecto.saludBucal.dto.request.UsuarioRequest;
import com.proyecto.saludBucal.dto.response.UsuarioResponse;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.exception.UsuarioNoEncontradoException;
import com.proyecto.saludBucal.exception.UsuarioDuplicadoException;
import com.proyecto.saludBucal.exception.OdontologoNoEncontradoException;
import com.proyecto.saludBucal.exception.ReglaUsuarioException;
import com.proyecto.saludBucal.mapper.UsuarioMapper;
import com.proyecto.saludBucal.repository.OdontologoRepository;
import com.proyecto.saludBucal.repository.PacienteRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.UsuarioService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final OdontologoRepository odontologoRepository;
    private final PacienteRepository pacienteRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuarioResponse registrarUsuario(UsuarioRequest request) {

        if (request.getRol() == Rol.ADMIN) {
            throw new ReglaUsuarioException(
                "No está permitido registrar administradores desde este módulo");
        }
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new UsuarioDuplicadoException(
                "Ya existe un usuario con ese nombre de usuario");
        }

        Odontologo odontologo = null;
        Paciente paciente = null;

        if (request.getRol() == Rol.ODONTOLOGO) {
            if (request.getOdontologoId() == null) {
                throw new ReglaUsuarioException(
                    "Debe seleccionar un odontólogo para esta cuenta");
            }
            if (request.getPacienteId() != null) {
                throw new ReglaUsuarioException(
                    "Una cuenta de odontólogo no puede asociarse a un paciente");
            }

            odontologo = odontologoRepository
                .findById(request.getOdontologoId())
                .orElseThrow(() -> new OdontologoNoEncontradoException(
                    "No se encontró el odontólogo indicado"));
            if (usuarioRepository.existsByOdontologo_Id(
                    request.getOdontologoId())) {
                throw new UsuarioDuplicadoException(
                    "Este odontólogo ya tiene una cuenta de acceso");
            }

        } else if (request.getRol() == Rol.PACIENTE) {
            if (request.getPacienteId() == null) {
                throw new ReglaUsuarioException(
                    "Debe seleccionar un paciente para esta cuenta");
            }
            if (request.getOdontologoId() != null) {
                throw new ReglaUsuarioException(
                    "Una cuenta de paciente no puede asociarse a un odontólogo");
            }
            paciente = pacienteRepository
                .findById(request.getPacienteId())
                .orElseThrow(() -> new ReglaUsuarioException(
                    "No se encontró el paciente indicado"));
            if (usuarioRepository.existsByPaciente_Id(
                    request.getPacienteId())) {
                throw new UsuarioDuplicadoException(
                    "Este paciente ya tiene una cuenta de acceso");
            }
        } else if (request.getOdontologoId() != null
                || request.getPacienteId() != null) {
            throw new ReglaUsuarioException(
                "Las cuentas de recepción no deben asociarse a pacientes ni odontólogos");
        }
        String passwordEncriptada =
            passwordEncoder.encode(request.getPassword());
        Usuario usuario = usuarioMapper.toEntity(
            request,
            passwordEncriptada,
            odontologo,
            paciente
        );
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponse(usuarioGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
            .stream()
            .map(usuarioMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarUsuarioPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new UsuarioNoEncontradoException(
                "No se encontró el usuario con ID: " + id));
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    public void cambiarEstadoUsuario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new UsuarioNoEncontradoException(
                "No se encontró el usuario con ID: " + id));
        if (usuario.getRol() == Rol.ADMIN && usuario.getActivo()) {
            long administradoresActivos =
                usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN);
            if (administradoresActivos <= 1) {
                throw new ReglaUsuarioException(
                    "No se puede desactivar al último administrador activo");
            }
        }
        usuario.setActivo(!usuario.getActivo());
        usuarioRepository.save(usuario);
    }

@Override
@Transactional
public void actualizarPreferenciaRecordatorios(Boolean recibirRecordatorios) {
    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();
    Usuario usuario = usuarioRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            ));
    if (usuario.getRol() != Rol.PACIENTE) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo los pacientes pueden modificar esta preferencia"
        );
    }
    usuario.setRecibirRecordatorios(recibirRecordatorios);
    usuarioRepository.save(usuario);
}

}
