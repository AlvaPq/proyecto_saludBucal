
package com.proyecto.saludBucal.service;

import java.util.List;

import com.proyecto.saludBucal.dto.request.UsuarioRequest;
import com.proyecto.saludBucal.dto.response.UsuarioResponse;

public interface UsuarioService {

    UsuarioResponse registrarUsuario(UsuarioRequest request);
    List<UsuarioResponse> listarUsuarios();
    UsuarioResponse buscarUsuarioPorId(Integer id);
    void cambiarEstadoUsuario(Integer id);
    void actualizarPreferenciaRecordatorios(Boolean recibirRecordatorios);
}
