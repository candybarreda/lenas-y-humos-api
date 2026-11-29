
package com.lenasyhumos.backend.dto;

import java.time.LocalDateTime;

public class ClientePerfilResponse {

    private Long id;
    private String nombre;
    private String telefono;
    private String email;
    private LocalDateTime creadoEn;

    public ClientePerfilResponse(
            Long id,
            String nombre,
            String telefono,
            String email,
            LocalDateTime creadoEn) {

        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.creadoEn = creadoEn;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }
}
