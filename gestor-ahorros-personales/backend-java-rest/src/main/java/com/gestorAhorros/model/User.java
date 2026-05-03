package com.gestorAhorros.model;

import java.time.LocalDateTime;

/**
 * Modelo de usuario del sistema.
 * Corresponde a la tabla 'users' de la base de datos.
 */
public class User {

    private int id;
    private String nombre;
    private String apellidos;
    private String email;
    private String passwordHash;
    private String salt;
    private LocalDateTime fechaRegistro;
    private boolean activo;

    public User() {}

    public User(int id, String nombre, String apellidos, String email,
                String passwordHash, String salt, LocalDateTime fechaRegistro, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.fechaRegistro = fechaRegistro;
        this.activo = activo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', nombre='" + nombre + "'}";
    }
}
