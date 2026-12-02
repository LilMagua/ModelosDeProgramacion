
package com.cineandes.web.controladores;

import com.cineandes.dominio.usuarios.Usuario;
import com.cineandes.servicios.UsuarioServicio;
import com.cineandes.web.dto.UsuarioRequest;
import com.cineandes.web.dto.UsuarioRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Este controlador atiende peticiones de API REST.
@RestController
@RequestMapping("/api/usuarios")
public class UsuariosRestControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuariosRestControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    // CONSULTAR TODOS LOS USUARIOS
    @GetMapping
    public ResponseEntity<List<UsuarioRespuesta>> listar() {

        List<UsuarioRespuesta> usuarios =
                usuarioServicio.listarTodos()
                        .stream()
                        .map(UsuarioRespuesta::new)
                        .toList();

        return ResponseEntity.ok(usuarios);
    }

    // CONSULTAR UN USUARIO POR ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        return usuarioServicio.buscarPorId(id)
                .<ResponseEntity<?>>map(usuario ->
                        ResponseEntity.ok(new UsuarioRespuesta(usuario))
                )
                .orElseGet(() ->
                        ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body("No existe un usuario con el ID " + id)
                );
    }

    // CREAR UN USUARIO
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody UsuarioRequest datos) {

        try {

            Usuario usuario = convertirAUsuario(datos);

            Usuario usuarioCreado = usuarioServicio.crear(usuario);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new UsuarioRespuesta(usuarioCreado));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ACTUALIZAR UN USUARIO
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody UsuarioRequest datos
    ) {

        try {

            Usuario usuario = convertirAUsuario(datos);

            Usuario usuarioActualizado =
                    usuarioServicio.actualizar(id, usuario);

            return ResponseEntity.ok(
                    new UsuarioRespuesta(usuarioActualizado)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // ELIMINAR UN USUARIO
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        try {

            usuarioServicio.eliminar(id);

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // CONVERTIR LOS DATOS RECIBIDOS EN UN OBJETO DEL DOMINIO
    private Usuario convertirAUsuario(UsuarioRequest datos) {

        if (datos == null) {
            throw new IllegalArgumentException(
                    "Los datos del usuario son obligatorios"
            );
        }

        return new Usuario(
                null,
                datos.getNombre(),
                datos.getUsername(),
                datos.getContrasena(),
                datos.getRol(),
                datos.getEdad(),
                datos.getTipoCliente()
        );
    }
}
