
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.compras.DetalleCompra;

import java.util.List;

// Valida los datos generales de una compra y sus detalles.
public class ValidadorCompra extends ValidadorCompraBase {

    private final ValidadorEntrada validadorEntrada;
    private final ValidadorDetalleCompra validadorDetalleCompra;

    public ValidadorCompra() {
        this.validadorEntrada = new ValidadorEntrada();
        this.validadorDetalleCompra = new ValidadorDetalleCompra();
    }

    @Override
    public void validar(Compra compra) {

        if (compra == null) {
            throw new IllegalArgumentException(
                    "La compra no puede ser nula."
            );
        }

        if (compra.getCliente() == null) {
            throw new IllegalArgumentException(
                    "La compra debe tener un cliente."
            );
        }

        if (compra.getFuncion() == null) {
            throw new IllegalArgumentException(
                    "La compra debe estar asociada a una función."
            );
        }

        if (compra.getEstado() == null) {
            throw new IllegalArgumentException(
                    "La compra debe tener un estado."
            );
        }

        if (compra.getCliente().getTipoCliente() == null) {
            throw new IllegalArgumentException(
                    "Debe especificarse el tipo de cliente."
            );
        }

        List<Entrada> entradas = compra.getEntradas();

        if (entradas == null || entradas.isEmpty()) {
            throw new IllegalArgumentException(
                    "La compra debe tener al menos una entrada."
            );
        }

        for (Entrada entrada : entradas) {
            validadorEntrada.validar(entrada);
        }

        List<DetalleCompra> detalles = compra.getDetalles();

        if (detalles != null) {
            for (DetalleCompra detalle : detalles) {
                validadorDetalleCompra.validar(detalle);
            }
        }

        // Si los datos generales son correctos, continúa con la cadena.
        validarSiguiente(compra);
    }
}
