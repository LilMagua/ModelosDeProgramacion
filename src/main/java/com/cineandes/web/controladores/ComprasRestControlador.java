
package com.cineandes.web.controladores;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.DetalleCompra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.servicios.CompraServicio;
import com.cineandes.web.dto.CompraRequest;
import com.cineandes.web.dto.CompraRespuesta;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Controlador REST para gestionar las compras.
// Los errores (400, 404, 409) los convierte a JSON ManejadorErroresRest.
@RestController
@RequestMapping("/api/compras")
public class ComprasRestControlador {

    private final CompraServicio compraServicio;

    public ComprasRestControlador(CompraServicio compraServicio) {
        this.compraServicio = compraServicio;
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
    public ResponseEntity<CompraRespuesta> buscarPorId(
            @PathVariable Long id
    ) {

        Compra compra = compraServicio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La compra no existe"
                ));

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Registrar una nueva compra.
    @PostMapping
    public ResponseEntity<CompraRespuesta> crear(
            @RequestBody CompraRequest solicitud
    ) {

        validarSolicitud(solicitud);

        List<Entrada> entradas = new ArrayList<>();

        for (String asiento : solicitud.getAsientos()) {
            entradas.add(new Entrada(null, asiento, BigDecimal.ZERO));
        }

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
    public ResponseEntity<CompraRespuesta> confirmar(
            @PathVariable Long id
    ) {

        Compra compra = compraServicio.confirmar(id);

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Cancelar una compra mediante la API REST.
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<CompraRespuesta> cancelar(
            @PathVariable Long id
    ) {

        Compra compra = compraServicio.cancelar(id);

        return ResponseEntity.ok(new CompraRespuesta(compra));
    }

    // Comprobar los datos obligatorios de la solicitud.
    // Sin esto, un campo ausente terminaría en un error 500.
    private void validarSolicitud(CompraRequest solicitud) {

        if (solicitud == null) {
            throw new IllegalArgumentException(
                    "Los datos de la compra son obligatorios"
            );
        }

        if (solicitud.getClienteId() == null) {
            throw new IllegalArgumentException("Debes indicar el cliente");
        }

        if (solicitud.getFuncionId() == null) {
            throw new IllegalArgumentException("Debes indicar la función");
        }

        if (solicitud.getAsientos() == null) {
            throw new IllegalArgumentException("Debes indicar los asientos");
        }
    }
}
