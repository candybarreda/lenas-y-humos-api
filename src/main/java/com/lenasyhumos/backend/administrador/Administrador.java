package com.lenasyhumos.backend.administrador;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "administradores")
public class Administrador {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "id", columnDefinition = "BIGINT UNSIGNED")
	    private Long id;

	    @Column(name = "nombre", nullable = false, length = 120)
	    private String nombre;

	    @Column(name = "email", nullable = false, unique = true, length = 180)
	    private String email;

	    @Column(name = "password_hash", nullable = false, length = 255)
	    private String passwordHash;

	    @Column(name = "rol", nullable = false, length = 30)
	    private String rol = "ADMIN";

	    @Column(name = "activo", nullable = false)
	    private Boolean activo = true;

	    @Column(name = "creado_en", nullable = false)
	    private LocalDateTime creadoEn;

	    public Administrador() {
	    }

	    @PrePersist
	    protected void antesDeGuardar() {
	        if (rol == null || rol.isBlank()) {
	            rol = "ADMIN";
	        }

	        if (activo == null) {
	            activo = true;
	        }

	        if (creadoEn == null) {
	            creadoEn = LocalDateTime.now();
	        }
	    }

	    public Long getId() {
	        return id;
	    }

	    public void setId(Long id) {
	        this.id = id;
	    }

	    public String getNombre() {
	        return nombre;
	    }

	    public void setNombre(String nombre) {
	        this.nombre = nombre;
	    }

	    public String getEmail() {
	        return email;
	    }

	    public void setEmail(String email) {
	        this.email = email;
	    }

	    public String getPasswordHash() {
	        return passwordHash;
	    }

	    public void setPasswordHash(String passwordHash) {
	        this.passwordHash = passwordHash;
	    }

	    public String getRol() {
	        return rol;
	    }

	    public void setRol(String rol) {
	        this.rol = rol;
	    }

	    public Boolean getActivo() {
	        return activo;
	    }

	    public void setActivo(Boolean activo) {
	        this.activo = activo;
	    }

	    public LocalDateTime getCreadoEn() {
	        return creadoEn;
	    }

	    public void setCreadoEn(LocalDateTime creadoEn) {
	        this.creadoEn = creadoEn;
	    }
	}
