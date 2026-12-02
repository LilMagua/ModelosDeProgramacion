
package com.cineandes.configuracion;

import com.cineandes.dominio.confiteria.ProductoCatalogo;
import com.cineandes.dominio.repositorios.ProductoCatalogoRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;

@Configuration
public class ProductosInicialesConfig {

    @Order(5)        
    @Bean
    CommandLineRunner cargarProductos(
            ProductoCatalogoRepositorio repositorio
    ) {
        return args -> {

            if (!repositorio.listarTodos().isEmpty()) {
                return;
            }

            repositorio.guardar(new ProductoCatalogo(
                    null, "Palomitas pequeñas", new BigDecimal("8000")
            ));

            repositorio.guardar(new ProductoCatalogo(
                    null, "Palomitas grandes", new BigDecimal("12000")
            ));

            repositorio.guardar(new ProductoCatalogo(
                    null, "Gaseosa pequeña", new BigDecimal("5000")
            ));

            repositorio.guardar(new ProductoCatalogo(
                    null, "Gaseosa grande", new BigDecimal("8000")
            ));

            repositorio.guardar(new ProductoCatalogo(
                    null, "Agua", new BigDecimal("4000")
            ));
        };
    }
}
