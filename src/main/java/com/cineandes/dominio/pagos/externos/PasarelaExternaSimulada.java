package com.cineandes.dominio.pagos.externos;

import java.math.BigDecimal;

// Simula una pasarela de pagos externa.
// Su contrato es diferente al que utiliza CineAndes.
public class PasarelaExternaSimulada {

    // Monto máximo que la pasarela simulada aprueba en un solo cobro.
    private static final BigDecimal LIMITE_COBRO = new BigDecimal("1000000");

    public String ejecutarCobro(
            String referencia,
            BigDecimal valor
    ) {

        System.out.println("=== PASARELA EXTERNA ===");
        System.out.println("Referencia: " + referencia);
        System.out.println("Valor del cobro: $" + valor);

        // Código 05: cobro rechazado por valor inválido.
        if (valor == null || valor.signum() <= 0) {
            return "05";
        }

        // Código 51: cobro rechazado por superar el límite simulado.
        if (valor.compareTo(LIMITE_COBRO) > 0) {
            return "51";
        }

        // Código 00 significa que el pago fue aprobado.
        return "00";
    }
}
