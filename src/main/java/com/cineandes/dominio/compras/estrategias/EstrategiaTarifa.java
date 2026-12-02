
package com.cineandes.dominio.compras.estrategias;

import java.math.BigDecimal;

public interface EstrategiaTarifa {

    BigDecimal calcularPrecio(BigDecimal precioBase);
}
