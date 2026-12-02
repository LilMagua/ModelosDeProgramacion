
package com.cineandes.web.controladores;

import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.dominio.usuarios.Usuario;
import com.cineandes.servicios.UsuarioServicio;
import com.cineandes.web.dto.UsuarioRequest;
import com.cineandes.web.dto.UsuarioRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Este controlador atiende peticiones de API REST.
// Los errores (400, 404, 409) los convierte a JSON ManejadorErroresRest.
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
    public ResponseEntity<UsuarioRespuesta> buscarPorId(@PathVariable Long id) {

        Usuario usuario = usuarioServicio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el ID " + id
                ));

        return ResponseEntity.ok(new UsuarioRespuesta(usuario));
    }

    // CREAR UN USUARIO
    @PostMapping
    public ResponseEntity<UsuarioRespuesta> crear(
            @RequestBody UsuarioRequest datos
    ) {

        Usuario usuario = convertirAUsuario(datos);

        Usuario usuarioCreado = usuarioServicio.crear(usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new UsuarioRespuesta(usuarioCreado));
    }

    // ACTUALIZAR UN USUARIO
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuesta> actualizar(
            @PathVariable Long id,
            @RequestBody UsuarioRequest datos
    ) {

        Usuario usuario = convertirAUsuario(datos);

        Usuario usuarioActualizado =
                usuarioServicio.actualizar(id, usuario);

        return ResponseEntity.ok(
                new UsuarioRespuesta(usuarioActualizado)
        );
    }

    // ELIMINAR UN USUARIO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        usuarioServicio.eliminar(id);

        return ResponseEntity.noContent().build();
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
