
package com.cineandes.dominio.salas.fabricas;

import com.cineandes.dominio.salas.TipoSala;

// Clase base para las fábricas de tipos de sala.
public abstract class TipoSalaFactory {

    // Cada fábrica concreta decidirá qué tipo de sala crear.
    public abstract TipoSala crearTipoSala();
}
