
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.Entrada;

import java.util.HashSet;
import java.util.Set;

// Comprueba que los asientos solicitados estén disponibles.
public class ValidadorDisponibilidadAsientos extends ValidadorCompraBase {

    private final DisponibilidadAsientos disponibilidadAsientos;

    public ValidadorDisponibilidadAsientos(
            DisponibilidadAsientos disponibilidadAsientos) {

        this.disponibilidadAsientos = disponibilidadAsientos;
    }

    @Override
    public void validar(Compra compra) {

        Set<String> asientosSolicitados = new HashSet<>();

        // Comprobar que no se repita un asiento en la misma compra.
        for (Entrada entrada : compra.getEntradas()) {

            String codigoAsiento = entrada.getCodigoAsiento();

            if (!asientosSolicitados.add(codigoAsiento)) {
                throw new IllegalArgumentException(
                        "El asiento " + codigoAsiento
                                + " está repetido en la compra."
                );
            }
        }

        // Consultar los asientos ocupados para la función.
        Set<String> asientosOcupados =
                disponibilidadAsientos.obtenerAsientosOcupados(
                        compra.getFuncion()
                );

        // Comprobar que ninguno de los asientos solicitados esté ocupado.
        for (String codigoAsiento : asientosSolicitados) {

            if (asientosOcupados.contains(codigoAsiento)) {
                throw new ConflictoException(
                        "El asiento " + codigoAsiento
                                + " ya está ocupado."
                );
            }
        }

        // Si los asientos están disponibles, continúa con el siguiente validador.
        validarSiguiente(compra);
    }
}
