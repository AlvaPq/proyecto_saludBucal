
package com.proyecto.saludBucal.impl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.proyecto.saludBucal.dto.request.UsuarioRequest;
import com.proyecto.saludBucal.dto.response.UsuarioResponse;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;

import com.proyecto.saludBucal.exception.ReglaUsuarioException;
import com.proyecto.saludBucal.exception.UsuarioDuplicadoException;
import com.proyecto.saludBucal.mapper.UsuarioMapper;
import com.proyecto.saludBucal.repository.OdontologoRepository;
import com.proyecto.saludBucal.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private OdontologoRepository odontologoRepository;
    @Mock
    private UsuarioMapper usuarioMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UsuarioServiceImpl usuarioService;
    @Test
    void registrarUsuario_DebeGuardarRecepcionistaCorrectamente() {
        UsuarioRequest request = new UsuarioRequest();
        request.setUsername("recepcion02");
        request.setPassword("Recepcion123");
        request.setNombreCompleto("María López");
        request.setRol(Rol.RECEPCIONISTA);

        Usuario usuario = Usuario.builder()
                .id(2)
                .username("recepcion02")
                .password("HASH_ENCRIPTADO")
                .nombreCompleto("María López")
                .rol(Rol.RECEPCIONISTA)
                .activo(true)
                .build();

        UsuarioResponse respuesta = UsuarioResponse.builder()
                .id(2)
                .username("recepcion02")
                .nombreCompleto("María López")
                .rol(Rol.RECEPCIONISTA)
                .activo(true)
                .build();

        when(usuarioRepository.existsByUsername("recepcion02"))
                .thenReturn(false);
        when(passwordEncoder.encode("Recepcion123"))
                .thenReturn("HASH_ENCRIPTADO");
        when(usuarioMapper.toEntity(
                request, "HASH_ENCRIPTADO", null, null))
                .thenReturn(usuario);
        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);
        when(usuarioMapper.toResponse(usuario))
                .thenReturn(respuesta);

        UsuarioResponse resultado =
                usuarioService.registrarUsuario(request);
        assertNotNull(resultado);
        assertEquals(2, resultado.getId());
        assertEquals("recepcion02", resultado.getUsername());
        assertEquals(Rol.RECEPCIONISTA, resultado.getRol());
        assertEquals(true, resultado.getActivo());
        verify(passwordEncoder).encode("Recepcion123");
        verify(usuarioRepository).save(usuario);
        verify(usuarioMapper).toEntity(
                request, "HASH_ENCRIPTADO", null,null);
    }
    @Test
    void registrarUsuario_DebeLanzarExcepcionSiUsernameExiste() {

        UsuarioRequest request = new UsuarioRequest();
        request.setUsername("recepcion02");
        request.setPassword("Recepcion123");
        request.setNombreCompleto("María López");
        request.setRol(Rol.RECEPCIONISTA);
        when(usuarioRepository.existsByUsername("recepcion02"))
                .thenReturn(true);
        assertThrows( UsuarioDuplicadoException.class,
                () -> usuarioService.registrarUsuario(request)
        );
        verify(usuarioRepository).existsByUsername("recepcion02");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
    @Test
    void registrarUsuario_DebeRechazarRegistroDeAdministrador() {

        UsuarioRequest request = new UsuarioRequest();
        request.setUsername("adminNuevo");
        request.setPassword("Admin12345");
        request.setNombreCompleto("Administrador Nuevo");
        request.setRol(Rol.ADMIN);
        assertThrows(ReglaUsuarioException.class,
                () -> usuarioService.registrarUsuario(request)
        );

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }
}
