
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.funciones.Funcion;

import java.util.Set;

// Define cómo consultar los asientos que ya están ocupados.
public interface DisponibilidadAsientos {

    Set<String> obtenerAsientosOcupados(Funcion funcion);
}
