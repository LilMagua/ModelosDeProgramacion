
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.DetalleCompra;

import java.math.BigDecimal;

// Comprueba que un producto o combo de confitería tenga datos válidos.
public class ValidadorDetalleCompra {

    public void validar(DetalleCompra detalle) {

        if (detalle == null) {
            throw new IllegalArgumentException("El detalle de compra no puede ser nulo.");
        }

        if (detalle.getDescripcion() == null
                || detalle.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción del producto es obligatoria.");
        }

        if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        if (detalle.getPrecioUnitario() == null
                || detalle.getPrecioUnitario().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }

        if (detalle.getSubtotal() == null
                || detalle.getSubtotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El subtotal debe ser mayor que cero.");
        }

        BigDecimal subtotalEsperado = detalle.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(detalle.getCantidad()));

        if (detalle.getSubtotal().compareTo(subtotalEsperado) != 0) {
            throw new IllegalArgumentException("El subtotal no coincide con la cantidad y el precio unitario.");
        }
    }
}
