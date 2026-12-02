
package com.cineandes.web.controladores;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.DetalleCompra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.servicios.CompraServicio;
import com.cineandes.servicios.PagoServicio;
import com.cineandes.web.dto.CompraRequest;
import com.cineandes.web.dto.CompraRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Controlador REST para gestionar las compras.
//
// No captura excepciones: las lanzadas por los servicios las convierte
// ManejadorErroresRest en 400, 402, 404 o 409 con el formato
// {"error": "mensaje"}.
@RestController
@RequestMapping("/api/compras")
public class ComprasRestControlador {

    private final CompraServicio compraServicio;
    private final PagoServicio pagoServicio;

    public ComprasRestControlador(
            CompraServicio compraServicio,
            PagoServicio pagoServicio
    ) {
        this.compraServicio = compraServicio;
        this.pagoServicio = pagoServicio;
    }

    // Consultar todas las compras.
    @GetMapping
    public ResponseEntity<List<CompraRespuesta>> listarTodas() {

        List<CompraRespuesta> compras = compraServicio.listarTodas()
                .stream()
                .map(CompraRespuesta::new)
                .toList();

        return ResponseEntity.ok(compras);
    }

    // Consultar una compra por su identificador.
    @GetMapping("/{id}")
    public ResponseEntity<CompraRespuesta> buscarPorId(@PathVariable Long id) {

        Compra compra = compraServicio.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("La compra no existe")
                );

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Registrar una nueva compra.
    @PostMapping
    public ResponseEntity<CompraRespuesta> crear(
            @RequestBody CompraRequest solicitud
    ) {

        if (solicitud.getAsientos() == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar al menos un asiento"
            );
        }

        List<Entrada> entradas = new ArrayList<>();

        for (String asiento : solicitud.getAsientos()) {
            entradas.add(new Entrada(null, asiento, BigDecimal.ZERO));
        }

        // Los productos de confitería son opcionales.
        List<DetalleCompra> detalles = solicitud.getDetalles() != null
                ? solicitud.getDetalles()
                : new ArrayList<>();

        Compra compra = compraServicio.crear(
                solicitud.getClienteId(),
                solicitud.getFuncionId(),
                entradas,
                detalles
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new CompraRespuesta(compra));
    }

    // Confirmar una compra mediante la API REST.
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<CompraRespuesta> confirmar(@PathVariable Long id) {

        Compra compra = compraServicio.confirmar(id);

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Cancelar una compra mediante la API REST.
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<CompraRespuesta> cancelar(@PathVariable Long id) {

        Compra compra = compraServicio.cancelar(id);

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Pagar una compra mediante la API REST.
    @PostMapping("/{id}/pagar")
    public ResponseEntity<CompraRespuesta> pagar(@PathVariable Long id) {

        Compra compra = pagoServicio.pagar(id);

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }
}
