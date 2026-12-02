
package com.cineandes.dominio.usuarios;

import com.cineandes.dominio.compras.TipoCliente;

public class Usuario {

    private Long id;
    private String nombre;
    private String username;
    private String contrasena;
    private Rol rol;
    private Integer edad;
    private TipoCliente tipoCliente;

    public Usuario() {
    }

    public Usuario(Long id, String nombre, String username,
                   String contrasena, Rol rol,
                   Integer edad, TipoCliente tipoCliente) {

        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.contrasena = contrasena;
        this.rol = rol;
        this.edad = edad;
        this.tipoCliente = tipoCliente;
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

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }
}
