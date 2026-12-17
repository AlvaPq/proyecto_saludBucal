
package com.proyecto.saludBucal.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.saludBucal.dto.request.UsuarioRequest;
import com.proyecto.saludBucal.dto.response.UsuarioResponse;
import com.proyecto.saludBucal.entity.Odontologo;
import com.proyecto.saludBucal.entity.Paciente;
import com.proyecto.saludBucal.entity.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(
            UsuarioRequest request,
            String passwordEncriptada,
            Odontologo odontologo,
            Paciente paciente) {

        return Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncriptada)
                .nombreCompleto(request.getNombreCompleto())
                .rol(request.getRol())
                .activo(true)
                .odontologo(odontologo)
                .paciente(paciente)
                .build();
    }

    public UsuarioResponse toResponse(Usuario usuario) {

        return UsuarioResponse.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .nombreCompleto(usuario.getNombreCompleto())
                .rol(usuario.getRol())
                .activo(usuario.getActivo())
                .odontologoId(
                    usuario.getOdontologo() != null
                        ? usuario.getOdontologo().getId()
                        : null
                )
                .pacienteId(
                    usuario.getPaciente() != null
                        ? usuario.getPaciente().getId()
                        : null
                )
                .build();
    }
}
