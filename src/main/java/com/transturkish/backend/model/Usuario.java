package com.transturkish.backend.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(nullable = false)
    private String claveHash;

    @Column(nullable = false)
    private String direccion;

    @Column(length = 64, unique = true)
    private String tokenHash;

    private Instant sesionExpira;

    public Usuario() {
    }

    public Usuario(
            String nombre,
            String correo,
            String claveHash,
            String direccion) {

        this.nombre = nombre;
        this.correo = correo;
        this.claveHash = claveHash;
        this.direccion = direccion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getSesionExpira() {
        return sesionExpira;
    }

    public void guardarSesion(
            String tokenHash,
            Instant expiracion) {

        this.tokenHash = tokenHash;
        this.sesionExpira = expiracion;
    }

    public void cerrarSesion() {
        this.tokenHash = null;
        this.sesionExpira = null;
    }
}