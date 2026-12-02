
package com.cineandes.web.controladores;

import com.cineandes.servicios.ResumenServicio;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Controlador REST para consultar el resumen de CineAndes.
@RestController
@RequestMapping("/api/resumen")
public class ResumenRestControlador {

    private final ResumenServicio resumenServicio;

    public ResumenRestControlador(ResumenServicio resumenServicio) {
        this.resumenServicio = resumenServicio;
    }

    // Consultar compras, entradas vendidas e ingresos.
    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerResumen() {

        return ResponseEntity.ok(
                resumenServicio.obtenerResumen()
        );
    }
}
