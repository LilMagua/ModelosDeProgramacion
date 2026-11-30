
package com.cineandes.web.dto;

import com.cineandes.dominio.usuarios.Rol;
import com.cineandes.dominio.usuarios.Usuario;

// Representa los datos que devolvemos desde la API.
// No incluye la contraseña.
public class UsuarioRespuesta {

    private Long id;
    private String nombre;
    private String username;
    private Rol rol;

    public UsuarioRespuesta(Usuario usuario) {
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.username = usuario.getUsername();
        this.rol = usuario.getRol();
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUsername() {
        return username;
    }

    public Rol getRol() {
        return rol;
    }
}
