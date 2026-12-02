package com.cineandes.config;

import com.cineandes.dominio.pagos.AdaptadorPasarelaPago;
import com.cineandes.dominio.pagos.PasarelaPago;
import com.cineandes.dominio.pagos.externos.PasarelaExternaSimulada;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configuración de la pasarela de pagos.
@Configuration
public class PasarelaPagoConfig {

    // Crear la pasarela externa simulada.
    @Bean
    public PasarelaExternaSimulada pasarelaExternaSimulada() {
        return new PasarelaExternaSimulada();
    }

    // Crear el adaptador que utilizará CineAndes.
    @Bean
    public PasarelaPago pasarelaPago(
            PasarelaExternaSimulada pasarelaExterna
    ) {
        return new AdaptadorPasarelaPago(pasarelaExterna);
    }
}