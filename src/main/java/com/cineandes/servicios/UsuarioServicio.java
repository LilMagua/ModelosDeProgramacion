
package com.cineandes.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.dominio.repositorios.UsuarioRepositorio;
import com.cineandes.dominio.usuarios.Rol;
import com.cineandes.dominio.usuarios.Usuario;

@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    // Registrar un usuario
    public Usuario crear(Usuario usuario) {

        validarDatos(usuario);

        Optional<Usuario> existente =
                usuarioRepositorio.buscarPorUsername(usuario.getUsername());

        if (existente.isPresent()) {
            throw new ConflictoException(
                    "Ya existe un usuario con ese nombre de usuario"
            );
        }

        usuario.setId(null);

        usuarioRepositorio.guardar(usuario);

        return usuario;
    }

    // Consultar todos los usuarios
    public List<Usuario> listarTodos() {
        return usuarioRepositorio.listarTodos();
    }

    // Consultar un usuario por ID
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepositorio.buscarPorId(id);
    }

    // Actualizar un usuario
    public Usuario actualizar(Long id, Usuario usuario) {

        Usuario usuarioActual = usuarioRepositorio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID " + id
                ));

        validarDatos(usuario);

        Optional<Usuario> usuarioConMismoUsername =
                usuarioRepositorio.buscarPorUsername(usuario.getUsername());

        if (usuarioConMismoUsername.isPresent()
                && !usuarioConMismoUsername.get().getId().equals(id)) {

            throw new ConflictoException(
                    "Ese nombre de usuario ya está registrado"
            );
        }

        if (usuarioActual.getRol() == Rol.ADMINISTRADOR
                && usuario.getRol() != Rol.ADMINISTRADOR) {

            comprobarUltimoAdministrador(usuarioActual);
        }

        usuario.setId(id);

        usuarioRepositorio.guardar(usuario);

        return usuario;
    }

    // Eliminar un usuario
    public void eliminar(Long id) {

        Usuario usuario = usuarioRepositorio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID " + id
                ));

        if (usuario.getRol() == Rol.ADMINISTRADOR) {
            comprobarUltimoAdministrador(usuario);
        }

        usuarioRepositorio.eliminar(id);
    }
    
    // Validar los datos del usuario
    private void validarDatos(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Los datos del usuario son obligatorios"
            );
        }

        if (usuario.getNombre() == null
                || usuario.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio"
            );
        }

        if (usuario.getUsername() == null
                || usuario.getUsername().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio"
            );
        }

        if (usuario.getContrasena() == null
                || usuario.getContrasena().isBlank()) {

            throw new IllegalArgumentException(
                    "La contraseña es obligatoria"
            );
        }

        if (usuario.getRol() == null) {
            throw new IllegalArgumentException(
                    "El rol es obligatorio"
            );
        }

        if (usuario.getRol() == Rol.USUARIO) {

            if (usuario.getEdad() == null || usuario.getEdad() <= 0) {
                throw new IllegalArgumentException(
                        "La edad es obligatoria y debe ser mayor que cero"
                );
            }

            if (usuario.getTipoCliente() == null) {
                throw new IllegalArgumentException(
                        "El tipo de cliente es obligatorio"
                );
            }
        }

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setUsername(usuario.getUsername().trim());
    }

    // Impedir que desaparezca el último administrador
    private void comprobarUltimoAdministrador(Usuario usuario) {

        long cantidadAdministradores = usuarioRepositorio.listarTodos()
                .stream()
                .filter(u -> u.getRol() == Rol.ADMINISTRADOR)
                .count();

        if (cantidadAdministradores <= 1) {
            throw new ConflictoException(
                    "No se puede eliminar o cambiar el rol del último administrador"
            );
        }
    }
}