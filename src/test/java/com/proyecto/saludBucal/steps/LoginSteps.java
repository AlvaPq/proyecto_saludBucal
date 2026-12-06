
package com.proyecto.saludBucal.steps;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.proyecto.saludBucal.dto.request.LoginRequest;
import com.proyecto.saludBucal.dto.response.LoginResponse;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.exception.CredencialesInvalidasException;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.AuthService;
import io.cucumber.java.es.Dado;
import io.cucumber.java.After;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;

public class LoginSteps {
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthService authService;
    private LoginResponse respuesta;
    private Usuario usuarioPrueba;
    
    @Dado("que existe un usuario recepcionista activo")
    public void existeUsuarioActivo() {
        String username = "cucumber_test_" + UUID.randomUUID();
        Usuario usuario = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode("Cucumber123"))
                .nombreCompleto("Usuario Cucumber")
                .rol(Rol.RECEPCIONISTA)
                .activo(true)
                .build();

        usuarioPrueba = usuarioRepository.saveAndFlush(usuario);
    }
    @Cuando("ingresa su nombre de usuario y contraseña correctos")
    public void ingresaCredencialesCorrectas() {
        LoginRequest request = LoginRequest.builder()
                .username(usuarioPrueba.getUsername())
                .password("Cucumber123")
                .build();
        respuesta = authService.login(request);
    }
    @Entonces("el sistema permite el inicio de sesión")
    public void sistemaPermiteLogin() {
        assertNotNull(respuesta);
        assertTrue(respuesta.getId() > 0);
    }

    @Entonces("genera un token JWT")
    public void generaTokenJWT() {
        assertNotNull(respuesta.getToken());
        assertTrue(!respuesta.getToken().isBlank());
    }
    @Cuando("ingresa una contraseña incorrecta")
    public void ingresaContrasenaIncorrecta() {
        LoginRequest request = LoginRequest.builder()
                .username(usuarioPrueba.getUsername())
                .password("Incorrecta123")
                .build();

        try {
            respuesta = authService.login(request);
        } catch (RuntimeException e) {
            respuesta = null;
        }
    }
    @Cuando("el usuario inactivo intenta iniciar sesión")
    public void usuarioInactivoIntentaLogin() {
        LoginRequest request = LoginRequest.builder()
                .username(usuarioPrueba.getUsername())
                .password("Cucumber123")
                .build();
        respuesta = null;
 assertThrows( CredencialesInvalidasException.class, () -> authService.login(request)
        );
    }
    @Entonces("el sistema rechaza el inicio de sesión")
    public void sistemaRechazaLogin() {
        assertTrue(respuesta == null);
    }
    @After
    public void limpiarUsuarioPrueba() {
        if (usuarioPrueba != null) {
            usuarioRepository.delete(usuarioPrueba);
            usuarioPrueba = null;
        }
    }
    @Dado("que existe un usuario recepcionista inactivo")
    public void existeUsuarioInactivo() {
    	String username = "inactivo_" + UUID.randomUUID().toString().substring(0, 8);
        Usuario usuario = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode("Cucumber123"))
                .nombreCompleto("Usuario Inactivo")
                .rol(Rol.RECEPCIONISTA)
                .activo(false)
                .build();
        usuarioPrueba = usuarioRepository.saveAndFlush(usuario);
    }
}
