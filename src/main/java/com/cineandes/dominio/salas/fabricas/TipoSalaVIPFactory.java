package com.cineandes.dominio.salas.fabricas;

import com.cineandes.dominio.salas.TipoSala;

import java.math.BigDecimal;

// Fábrica encargada de crear el tipo de sala VIP.
public class TipoSalaVIPFactory extends TipoSalaFactory {

    @Override
    public TipoSala crearTipoSala() {

        return new TipoSala(
                null,
                "VIP",
                "Sala premium con asientos reclinables y mayor comodidad.",
                new BigDecimal("20000.00")
        );
    }
}