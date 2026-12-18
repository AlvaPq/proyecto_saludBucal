
package com.proyecto.saludBucal.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {"security.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="})
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Test
    void login_DebeAutenticarYGenerarTokenJWT() throws Exception {
        Usuario usuario = Usuario.builder()
                .username("login_test")
                .password(passwordEncoder.encode("Login12345"))
                .nombreCompleto("Usuario de Integracion")
                .rol(Rol.RECEPCIONISTA)
                .activo(true)
                .build();
        Usuario usuarioGuardado =
                usuarioRepository.saveAndFlush(usuario);
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                       "username": "login_test",
                        "password": "Login12345" } """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.id").value(usuarioGuardado.getId()))
                .andExpect(jsonPath("$.username").value("login_test"))
                .andExpect(jsonPath("$.nombreCompleto")
                        .value("Usuario de Integracion"))
                .andExpect(jsonPath("$.rol").value("RECEPCIONISTA"));
    }
    @Test
    void login_DebeRechazarCredencialesIncorrectas() throws Exception {
        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                { "username": "usuario_inexistente",
                   "password": "ClaveIncorrecta123" }"""))
            .andExpect(status().isUnauthorized());
    }
    @Test
    void accesoSinToken_DebeRechazarLaSolicitud() throws Exception {
        mockMvc.perform(get("/api/pacientes")).andExpect(status().isUnauthorized());
    }
    @Test
    void accesoConTokenValido_DebePermitirLaSolicitud() throws Exception {
        Usuario usuario = Usuario.builder()
            .username("acceso_test")
            .password(passwordEncoder.encode("Acceso12345"))
            .nombreCompleto("Usuario de Prueba")
            .rol(Rol.RECEPCIONISTA)
            .activo(true)
            .build();
        usuarioRepository.saveAndFlush(usuario);
        String respuestaLogin = mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"username": "acceso_test",
                   "password": "Acceso12345" }"""))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode json = new ObjectMapper().readTree(respuestaLogin);
        String token = json.get("token").asText();
        mockMvc.perform(get("/api/pacientes")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }
    @Test
    void accesoConTokenInvalido_DebeRechazarLaSolicitud() throws Exception {
        mockMvc.perform(get("/api/pacientes")
            .header("Authorization", "Bearer token_invalido"))
            .andExpect(status().isUnauthorized());
    }
    @Test
    void accesoUsuarioDesactivado_DebeRechazarLaSolicitud() throws Exception {
        Usuario usuario = Usuario.builder()
            .username("usuario_inactivo_test")
            .password(passwordEncoder.encode("Acceso12345"))
            .nombreCompleto("Usuario Inactivo")
            .rol(Rol.RECEPCIONISTA)
            .activo(true)
            .build();
        Usuario usuarioGuardado = usuarioRepository.saveAndFlush(usuario);
        String respuestaLogin = mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"username": "usuario_inactivo_test",
                 "password": "Acceso12345"}
                """))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode json = new ObjectMapper().readTree(respuestaLogin);
        String token = json.get("token").asText();
        usuarioGuardado.setActivo(false);
        usuarioRepository.saveAndFlush(usuarioGuardado);
        mockMvc.perform(get("/api/pacientes")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isUnauthorized());
    }
}
