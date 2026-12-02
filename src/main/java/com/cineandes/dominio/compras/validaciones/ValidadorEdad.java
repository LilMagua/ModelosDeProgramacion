
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.peliculas.Pelicula;

// Comprueba que el cliente cumpla la edad mínima de la película.
public class ValidadorEdad extends ValidadorCompraBase {

    @Override
    public void validar(Compra compra) {

        Integer edadCliente = compra.getCliente().getEdad();

        if (edadCliente == null || edadCliente < 0) {
            throw new IllegalArgumentException(
                    "La edad del cliente debe ser válida."
            );
        }

        Funcion funcion = compra.getFuncion();
        Pelicula pelicula = funcion.getPelicula();

        if (pelicula == null || pelicula.getClasificacion() == null) {
            throw new IllegalArgumentException(
                    "La película no tiene una clasificación válida."
            );
        }

        String clasificacion = pelicula.getClasificacion();

        int edadMinima;

        switch (clasificacion) {
            case "TP":
                edadMinima = 0;
                break;

            case "12+":
                edadMinima = 12;
                break;

            default:
                throw new IllegalArgumentException(
                        "La clasificación " + clasificacion
                                + " no está configurada en el sistema."
                );
        }

        if (edadCliente < edadMinima) {
            throw new IllegalArgumentException(
                    "El cliente no cumple la edad mínima de "
                            + edadMinima + " años para esta película."
            );
        }

        // Si cumple la edad mínima, continúa con el siguiente validador.
        validarSiguiente(compra);
    }
}
