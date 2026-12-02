
package com.cineandes.dominio.compras.estrategias;

import java.math.BigDecimal;

public class TarifaEstudiante implements EstrategiaTarifa {

    @Override
    public BigDecimal calcularPrecio(BigDecimal precioBase) {
        return precioBase.multiply(new BigDecimal("0.85"));
    }
}
