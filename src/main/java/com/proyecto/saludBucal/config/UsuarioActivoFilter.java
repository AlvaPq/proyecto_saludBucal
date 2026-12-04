
package com.proyecto.saludBucal.config;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.proyecto.saludBucal.entity.Usuario;
import com.proyecto.saludBucal.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsuarioActivoFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth
                && authentication.isAuthenticated()) {
        	Object idClaim = jwtAuth.getToken().getClaims().get("id");
        	Integer usuarioId = null;
        	if (idClaim instanceof Number) {
        	    usuarioId = ((Number) idClaim).intValue();
        	}
        	Usuario usuario = usuarioId != null
        	        ? usuarioRepository.findById(usuarioId).orElse(null)
        	        : null;
            
            if (usuario == null ||
                    !Boolean.TRUE.equals(usuario.getActivo())) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(
                    "{\"status\":401,\"error\":\"No autorizado\","
                    + "\"mensaje\":\"El usuario está inactivo o no existe\"}"
                );
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
