package com.lenasyhumos.backend.dto;

public class AuthResponse {

    private String token;
    private String tipo;
    private String nombre;
    private String email;
    private String rol;

    public AuthResponse(String token, String tipo, String nombre,
                        String email, String rol) {
        this.token = token;
        this.tipo = tipo;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getRol() {
        return rol;
    }
}
