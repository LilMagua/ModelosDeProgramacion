
package com.cineandes.dominio.pagos;

import java.math.BigDecimal;

// Adaptador que conecta la aplicación con una pasarela de pago simulada.
public class PasarelaPagoSimulada implements PasarelaPago {

    @Override
    public boolean procesarPago(Long compraId, BigDecimal monto) {

        // Simular una respuesta exitosa de la pasarela externa.
        System.out.println("Procesando pago de la compra: " + compraId);
        System.out.println("Monto del pago: $" + monto);

        return true;
    }
}
