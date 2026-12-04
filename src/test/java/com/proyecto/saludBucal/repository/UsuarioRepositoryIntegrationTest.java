
package com.proyecto.saludBucal.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class UsuarioRepositoryIntegrationTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void guardarUsuario_DebePersistirYRecuperarCorrectamente() {
        Usuario usuario = Usuario.builder()
                .username("prueba_integracion")
                .password("HASH_DE_PRUEBA")
                .nombreCompleto("Usuario de Prueba")
                .rol(Rol.RECEPCIONISTA)
                .activo(true)
                .build();

        usuarioRepository.saveAndFlush(usuario);
        Usuario encontrado = usuarioRepository
                .findByUsername("prueba_integracion")
                .orElse(null);
        assertNotNull(encontrado);
        assertNotNull(encontrado.getId());
        assertEquals("prueba_integracion", encontrado.getUsername());
        assertEquals("Usuario de Prueba", encontrado.getNombreCompleto());
        assertEquals(Rol.RECEPCIONISTA, encontrado.getRol());
        assertEquals(true, encontrado.getActivo());
    }
}
