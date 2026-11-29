
package com.lenasyhumos.backend.service;

import com.lenasyhumos.backend.administrador.Administrador;
import com.lenasyhumos.backend.dto.AuthResponse;
import com.lenasyhumos.backend.dto.LoginRequest;
import com.lenasyhumos.backend.dto.RegistroRequest;
import com.lenasyhumos.backend.repository.AdministradorRepository;
import com.lenasyhumos.backend.repository.UsuarioRepository;
import com.lenasyhumos.backend.security.JwtService;
import com.lenasyhumos.backend.usuario.Usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            AdministradorRepository administradorRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // REGISTRO DE CLIENTES
    public AuthResponse registrarCliente(RegistroRequest request) {

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El correo electrónico ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setTelefono(request.getTelefono());
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setActivo(true);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        String token = jwtService.generarToken(
                usuarioGuardado.getEmail(),
                "CLIENTE"
        );

        return new AuthResponse(
                token,
                "Bearer",
                usuarioGuardado.getNombre(),
                usuarioGuardado.getEmail(),
                "CLIENTE"
        );
    }

    // INICIO DE SESIÓN DE CLIENTES
    public AuthResponse iniciarSesion(LoginRequest request) {

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Correo o contraseña incorrectos")
                );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new RuntimeException("La cuenta está desactivada");
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                usuario.getPasswordHash()
        )) {
            throw new RuntimeException("Correo o contraseña incorrectos");
        }

        String token = jwtService.generarToken(
                usuario.getEmail(),
                "CLIENTE"
        );

        return new AuthResponse(
                token,
                "Bearer",
                usuario.getNombre(),
                usuario.getEmail(),
                "CLIENTE"
        );
    }

    // INICIO DE SESIÓN DE ADMINISTRADORES
    public AuthResponse iniciarSesionAdministrador(LoginRequest request) {

        Administrador administrador = administradorRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Correo o contraseña incorrectos")
                );

        if (!Boolean.TRUE.equals(administrador.getActivo())) {
            throw new RuntimeException("La cuenta está desactivada");
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                administrador.getPasswordHash()
        )) {
            throw new RuntimeException("Correo o contraseña incorrectos");
        }

        String token = jwtService.generarTokenAdministrador(
                administrador.getEmail(),
                "ADMIN",
                administrador.getId()
        );

        return new AuthResponse(
                token,
                "Bearer",
                administrador.getNombre(),
                administrador.getEmail(),
                "ADMIN"
        );
    }
}
