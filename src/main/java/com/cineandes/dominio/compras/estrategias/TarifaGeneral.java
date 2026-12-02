
package com.cineandes.dominio.compras.estrategias;

import java.math.BigDecimal;

public class TarifaGeneral implements EstrategiaTarifa {

    @Override
    public BigDecimal calcularPrecio(BigDecimal precioBase) {
        return precioBase;
    }
}
