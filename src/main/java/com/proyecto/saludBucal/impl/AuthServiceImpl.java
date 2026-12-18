
package com.proyecto.saludBucal.impl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.proyecto.saludBucal.dto.request.LoginRequest;
import com.proyecto.saludBucal.dto.response.LoginResponse;
import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.UsuarioRepository;
import com.proyecto.saludBucal.service.AuthService;
import com.proyecto.saludBucal.exception.CredencialesInvalidasException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new CredencialesInvalidasException(
                        "Usuario o contraseña incorrectos"));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new CredencialesInvalidasException(
                    "Usuario o contraseña incorrectos");
        }
        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new CredencialesInvalidasException(
                    "Usuario o contraseña incorrectos");  }
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("saludBucal")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(1, ChronoUnit.HOURS))
                .subject(usuario.getUsername())
                .claims(claimsMap -> {
                    claimsMap.put("id", usuario.getId());
                    claimsMap.put("nombreCompleto", usuario.getNombreCompleto());
                    claimsMap.put("rol", usuario.getRol().name());
                })
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),  claims )
        ).getTokenValue();
        return LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .id(usuario.getId())
                .username(usuario.getUsername())
                .nombreCompleto(usuario.getNombreCompleto())
                .rol(usuario.getRol().name())
                .odontologoId(usuario.getOdontologo() == null ? null : usuario.getOdontologo().getId())
                .build();
    }
}
