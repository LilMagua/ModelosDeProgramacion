package com.cineandes.dominio.pagos;

import com.cineandes.dominio.pagos.externos.PasarelaExternaSimulada;

import java.math.BigDecimal;

// Adaptador que conecta CineAndes con la pasarela externa.
public class AdaptadorPasarelaPago implements PasarelaPago {

    private final PasarelaExternaSimulada pasarelaExterna;

    public AdaptadorPasarelaPago(
            PasarelaExternaSimulada pasarelaExterna
    ) {
        this.pasarelaExterna = pasarelaExterna;
    }

    @Override
    public boolean procesarPago(Long compraId, BigDecimal monto) {

        // Convertir el identificador de compra al formato externo.
        String referencia = "COMPRA-" + compraId;

        // Invocar la pasarela externa con su propio contrato.
        String respuesta = pasarelaExterna.ejecutarCobro(
                referencia,
                monto
        );

        // Traducir la respuesta externa al formato de CineAndes.
        return "00".equals(respuesta);
    }
}