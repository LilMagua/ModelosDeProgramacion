package com.cineandes.dominio.pagos.externos;

import java.math.BigDecimal;

// Simula una pasarela de pagos externa.
// Su contrato es diferente al que utiliza CineAndes.
public class PasarelaExternaSimulada {

    public String ejecutarCobro(
            String referencia,
            BigDecimal valor
    ) {

        System.out.println("=== PASARELA EXTERNA ===");
        System.out.println("Referencia: " + referencia);
        System.out.println("Valor del cobro: $" + valor);

        // Código 00 significa que el pago fue aprobado.
        return "00";
    }
}