
package com.cineandes.web.controladores;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.Entrada;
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
import java.util.Optional;
import java.util.Map;

// Controlador REST para gestionar las compras.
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
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        Optional<Compra> compra = compraServicio.buscarPorId(id);

        if (compra.isPresent()) {

            return ResponseEntity.ok(
                    new CompraRespuesta(compra.get())
            );

        } else {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("La compra no existe");
        }
    }

    // Registrar una nueva compra.
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CompraRequest solicitud) {

        try {

            List<Entrada> entradas = new ArrayList<>();

            for (String asiento : solicitud.getAsientos()) {
                entradas.add(new Entrada(null, asiento, BigDecimal.ZERO));
            }

            Compra compra = compraServicio.crear(
                    solicitud.getClienteId(),
                    solicitud.getFuncionId(),
                    entradas,
                    solicitud.getDetalles()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new CompraRespuesta(compra));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Confirmar una compra mediante la API REST.
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmar(@PathVariable Long id) {

        try {

            Compra compra = compraServicio.confirmar(id);

            return ResponseEntity.ok(
                    new CompraRespuesta(compra)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Cancelar una compra mediante la API REST.
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {

        try {

            Compra compra = compraServicio.cancelar(id);

            return ResponseEntity.ok(
                    new CompraRespuesta(compra)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Pagar una compra mediante la API REST.
    @PostMapping("/{id}/pagar")
    public ResponseEntity<?> pagar(@PathVariable Long id) {

        try {

            Compra compra = pagoServicio.pagar(id);

            return ResponseEntity.ok(
                    new CompraRespuesta(compra)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
