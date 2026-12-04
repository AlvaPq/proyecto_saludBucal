
package com.proyecto.saludBucal.impl;

import java.util.List;
import com.proyecto.saludBucal.exception.UsuarioNoEncontradoException;
import com.proyecto.saludBucal.exception.UsuarioDuplicadoException;
import com.proyecto.saludBucal.exception.OdontologoNoEncontradoException;
import com.proyecto.saludBucal.exception.ReglaUsuarioException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.proyecto.saludBucal.dto.request.UsuarioRequest;
import com.proyecto.saludBucal.dto.response.UsuarioResponse;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.mapper.UsuarioMapper;
import com.proyecto.saludBucal.repository.OdontologoRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.UsuarioService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final OdontologoRepository odontologoRepository;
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
        if (request.getRol() == Rol.ODONTOLOGO) {
            if (request.getOdontologoId() == null) {
            	throw new ReglaUsuarioException(
                        "Debe seleccionar un odontólogo para esta cuenta");
            }

            odontologo = odontologoRepository.findById(request.getOdontologoId())
                    .orElseThrow(() -> new OdontologoNoEncontradoException(
                            "No se encontró el odontólogo indicado"));
            boolean yaTieneCuenta = usuarioRepository.existsByOdontologo_Id(
                    request.getOdontologoId());
            if (yaTieneCuenta) {
                throw new UsuarioDuplicadoException(
                        "Este odontólogo ya tiene una cuenta de acceso");}

        } else if (request.getOdontologoId() != null) {
            throw new ReglaUsuarioException(
                    "Solo los usuarios con rol ODONTOLOGO pueden asociarse a un odontólogo");
        }
        String passwordEncriptada = passwordEncoder.encode(request.getPassword());
        Usuario usuario = usuarioMapper.toEntity(
                request, passwordEncriptada, odontologo);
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
}
