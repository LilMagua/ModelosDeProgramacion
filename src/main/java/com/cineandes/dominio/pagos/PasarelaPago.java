
package com.cineandes.dominio.pagos;

import java.math.BigDecimal;

// Contrato que debe cumplir cualquier pasarela de pago.
public interface PasarelaPago {

    boolean procesarPago(Long compraId, BigDecimal monto);
}
