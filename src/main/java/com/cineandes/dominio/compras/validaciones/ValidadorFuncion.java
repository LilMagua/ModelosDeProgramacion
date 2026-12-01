
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.funciones.Funcion;

import java.time.LocalDateTime;

// Comprueba que la función permita realizar nuevas compras.
public class ValidadorFuncion extends ValidadorCompraBase {

    // Minutos antes del inicio en los que se cierran las ventas.
    private static final int MINUTOS_CIERRE_VENTAS = 15;

    @Override
    public void validar(Compra compra) {

        Funcion funcion = compra.getFuncion();

        if (funcion.getFechaHora() == null) {
            throw new IllegalArgumentException(
                    "La función no tiene una fecha y hora válida."
            );
        }

        if (!"PROGRAMADA".equals(funcion.getEstado())) {
            throw new IllegalArgumentException(
                    "La función no está disponible para la venta."
            );
        }

        LocalDateTime cierreVentas = funcion.getFechaHora()
                .minusMinutes(MINUTOS_CIERRE_VENTAS);

        if (!LocalDateTime.now().isBefore(cierreVentas)) {
            throw new IllegalArgumentException(
                    "La venta de entradas para esta función ya está cerrada."
            );
        }

        // Si la función es válida, continúa con el siguiente validador.
        validarSiguiente(compra);
    }
}
