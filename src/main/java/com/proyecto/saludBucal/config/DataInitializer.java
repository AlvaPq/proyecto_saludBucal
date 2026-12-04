
package com.proyecto.saludBucal.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner crearAdministradorInicial() {
        return args -> {
            if (!usuarioRepository.existsByUsername("admin")) {
                Usuario administrador = Usuario.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("Admin123*"))
                        .nombreCompleto("Administrador General")
                        .rol(Rol.ADMIN)
                        .activo(true)
                        .build();
                usuarioRepository.save(administrador);
                System.out.println("Administrador inicial creado correctamente.");
            }
        };
    }
}
