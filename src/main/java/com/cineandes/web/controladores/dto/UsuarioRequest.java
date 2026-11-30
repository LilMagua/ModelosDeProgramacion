
package com.cineandes.web.dto;

import com.cineandes.dominio.usuarios.Rol;

// Representa los datos que recibimos desde la API.
public class UsuarioRequest {

    private String nombre;
    private String username;
    private String contrasena;
    private Rol rol;

    public UsuarioRequest() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
