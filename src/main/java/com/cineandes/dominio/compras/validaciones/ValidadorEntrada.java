
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Entrada;

import java.math.BigDecimal;

// Comprueba que una entrada tenga información válida.
public class ValidadorEntrada {

    public void validar(Entrada entrada) {

        if (entrada == null) {
            throw new IllegalArgumentException("La entrada no puede ser nula.");
        }

        if (entrada.getCodigoAsiento() == null
                || entrada.getCodigoAsiento().isBlank()) {
            throw new IllegalArgumentException("El código del asiento es obligatorio.");
        }

        if (entrada.getPrecio() == null
                || entrada.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio de la entrada debe ser mayor que cero.");
        }
    }
}
