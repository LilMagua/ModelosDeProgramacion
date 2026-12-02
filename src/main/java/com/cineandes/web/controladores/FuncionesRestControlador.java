package com.cineandes.web.controladores;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.servicios.FuncionServicio;
import com.cineandes.web.dto.FuncionRespuesta;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controlador REST para consultar las funciones.
@RestController
@RequestMapping("/api/funciones")
public class FuncionesRestControlador {

    private final FuncionServicio funcionServicio;

    public FuncionesRestControlador(FuncionServicio funcionServicio) {
        this.funcionServicio = funcionServicio;
    }

    // Consultar todas las funciones y sus sillas disponibles.
    @GetMapping
    public ResponseEntity<List<FuncionRespuesta>> listarTodas() {

        List<FuncionRespuesta> funciones = funcionServicio.listarTodas()
                .stream()
                .map(funcion -> new FuncionRespuesta(
                        funcion,
                        funcionServicio.obtenerSillasDisponibles(funcion)
                ))
                .toList();

        return ResponseEntity.ok(funciones);
    }
}