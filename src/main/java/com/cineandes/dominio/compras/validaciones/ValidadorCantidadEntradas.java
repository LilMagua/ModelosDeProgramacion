
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;

// Limita la cantidad de entradas permitidas por compra.
public class ValidadorCantidadEntradas extends ValidadorCompraBase {

    private static final int MAXIMO_ENTRADAS = 10;

    @Override
    public void validar(Compra compra) {

        int cantidadEntradas = compra.getEntradas().size();

        if (cantidadEntradas > MAXIMO_ENTRADAS) {
            throw new IllegalArgumentException(
                    "Una compra no puede superar las "
                            + MAXIMO_ENTRADAS + " entradas."
            );
        }

        // Si cumple el límite, continúa con el siguiente validador.
        validarSiguiente(compra);
    }
}
