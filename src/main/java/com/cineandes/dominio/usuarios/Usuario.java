// 	Es el molde de un usuario. Define sus datos: nombre, username, contraseña, ID y rol.

package com.cineandes.dominio.usuarios;

public class Usuario {

    private Long id;
    private String nombre;
    private String username;
    private String contrasena;
    private Rol rol;

    // Constructor vacío
    public Usuario() {
    }

    // Constructor con todos los atributos
    public Usuario(Long id, String nombre, String username,String contrasena, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    // Obtener el ID
    public Long getId() {
        return id;
    }

    // Modificar el ID
    public void setId(Long id) {
        this.id = id;
    }

    // Obtener el nombre
    public String getNombre() {
        return nombre;
    }

    // Modificar el nombre
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Obtener el username
    public String getUsername() {
        return username;
    }

    // Modificar el username
    public void setUsername(String username) {
        this.username = username;
    }

    // Obtener la contraseña
    public String getContrasena() {
        return contrasena;
    }

    // Modificar la contraseña
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // Obtener el rol
    public Rol getRol() {
        return rol;
    }

    // Modificar el rol
    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
