package com.cineandes.web.controladores;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.servicios.FuncionServicio;
import com.cineandes.web.dto.FuncionRequest;
import com.cineandes.web.dto.FuncionRespuesta;

@RestController
@RequestMapping("/api/funciones")
public class FuncionesRestControlador {

    private final FuncionServicio funcionServicio;

    public FuncionesRestControlador(FuncionServicio funcionServicio) {
        this.funcionServicio = funcionServicio;
    }

    @GetMapping
    public ResponseEntity<List<FuncionRespuesta>> listar() {

        List<FuncionRespuesta> funciones =
                funcionServicio.listarTodas()
                        .stream()
                        .map(FuncionRespuesta::new)
                        .toList();

        return ResponseEntity.ok(funciones);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        return funcionServicio.buscarPorId(id)
                .<ResponseEntity<?>>map(funcion ->
                        ResponseEntity.ok(new FuncionRespuesta(funcion))
                )
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("La función no existe")
                );
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody FuncionRequest datos) {

        try {

            Funcion funcion = convertirAFuncion(datos);

            Funcion creada = funcionServicio.crear(funcion);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new FuncionRespuesta(creada));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody FuncionRequest datos
    ) {

        try {

            Funcion funcion = convertirAFuncion(datos);

            Funcion actualizada =
                    funcionServicio.actualizar(id, funcion);

            return ResponseEntity.ok(new FuncionRespuesta(actualizada));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        try {

            funcionServicio.eliminar(id);

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Funcion convertirAFuncion(FuncionRequest datos) {

        if (datos == null) {
            throw new IllegalArgumentException(
                    "Los datos de la función son obligatorios"
            );
        }

        Pelicula pelicula = new Pelicula();
        pelicula.setId(datos.getPeliculaId());

        Sala sala = new Sala();
        sala.setId(datos.getSalaId());

        return new Funcion(
                null,
                pelicula,
                sala,
                datos.getFechaHora(),
                datos.getPrecioBase(),
                datos.getEstado()
        );
    }
}