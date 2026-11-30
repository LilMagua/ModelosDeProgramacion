
package com.cineandes.dominio.salas.fabricas;

import com.cineandes.dominio.salas.TipoSala;

import java.math.BigDecimal;

// Fábrica encargada de crear el tipo de sala 2D.
public class TipoSala2DFactory extends TipoSalaFactory {

    @Override
    public TipoSala crearTipoSala() {

        return new TipoSala(
                // null, porque PostgreSQL lo asignará cuando guardemos el registro.
                null,
                "2D",
                "Sala tradicional con proyección bidimensional.",
                BigDecimal.ZERO
        );
    }
}
