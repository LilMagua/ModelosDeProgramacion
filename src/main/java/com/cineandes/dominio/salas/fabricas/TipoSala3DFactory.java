package com.cineandes.dominio.salas.fabricas;

import com.cineandes.dominio.salas.TipoSala;

import java.math.BigDecimal;

// Fábrica encargada de crear el tipo de sala 3D.
public class TipoSala3DFactory extends TipoSalaFactory {

    @Override
    public TipoSala crearTipoSala() {

        return new TipoSala(
                null,
                "3D",
                "Sala con proyección tridimensional y gafas especiales.",
                new BigDecimal("10000.00")
        );
    }
}