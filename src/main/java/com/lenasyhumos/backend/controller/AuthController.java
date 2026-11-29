package com.lenasyhumos.backend.controller;

import com.lenasyhumos.backend.dto.AuthResponse;
import com.lenasyhumos.backend.dto.LoginRequest;
import com.lenasyhumos.backend.dto.RegistroRequest;
import com.lenasyhumos.backend.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(
            @RequestBody RegistroRequest request) {

        AuthResponse response = authService.registrarCliente(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> iniciarSesion(
            @RequestBody LoginRequest request) {

        AuthResponse response = authService.iniciarSesion(request);

        return ResponseEntity.ok(response);
        
    }
    @PostMapping("/admin/login")
    public ResponseEntity<AuthResponse> iniciarSesionAdministrador(
            @RequestBody LoginRequest request) {

        AuthResponse response =
                authService.iniciarSesionAdministrador(request);

        return ResponseEntity.ok(response);
    }
}