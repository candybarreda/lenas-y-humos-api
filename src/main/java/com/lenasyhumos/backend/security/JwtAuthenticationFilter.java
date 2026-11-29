package com.lenasyhumos.backend.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        final String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {
            String email = jwtService.extraerEmail(token);
            String rol = jwtService.extraerRol(token);
            
            Long administradorId = null;

            if ("ADMIN".equals(rol)) {
                administradorId = jwtService.extraerAdministradorId(token);
            }

            if (email != null &&
                    rol != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null &&
                    jwtService.validarToken(token, email)) {

                String autoridad = "ROLE_" + rol;

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(new SimpleGrantedAuthority(autoridad))
                        );

                authentication.setDetails(administradorId);

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
                System.out.println("JWT: Usuario autenticado: " + email);
                System.out.println("JWT: Rol recibido: " + rol);
                System.out.println("JWT: Autoridad asignada: " + autoridad);
            }

        } catch (JwtException | IllegalArgumentException e) {
        	System.out.println("JWT ERROR: " + e.getClass().getSimpleName());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}