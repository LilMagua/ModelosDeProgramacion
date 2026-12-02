
package com.cineandes.config;

import com.cineandes.dominio.repositorios.TipoSalaRepositorio;
import com.cineandes.dominio.salas.TipoSala;
import com.cineandes.dominio.salas.fabricas.TipoSala2DFactory;
import com.cineandes.dominio.salas.fabricas.TipoSala3DFactory;
import com.cineandes.dominio.salas.fabricas.TipoSalaVIPFactory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;


/* 
- @Configuration: indica que esta clase contiene configuración de Spring.

- CommandLineRunner: permite ejecutar código automáticamente cuando Spring Boot termina de iniciar.

- TipoSalaRepositorio: nos permite guardar los objetos en PostgreSQL sin depender directamente de JPA.
*/
@Configuration
public class DatosInicialesConfig {

    @Order(1)
    @Bean
    public CommandLineRunner inicializarTiposSala(
            TipoSalaRepositorio tipoSalaRepositorio
    ) {

        return args -> {

            // Evitamos insertar los mismos tipos cada vez que iniciamos la aplicación.
            if (!tipoSalaRepositorio.listarTodos().isEmpty()) {
                return;
            }

            // Creamos los tipos de sala utilizando Factory Method.
            TipoSala tipo2D = new TipoSala2DFactory().crearTipoSala();
            TipoSala tipo3D = new TipoSala3DFactory().crearTipoSala();
            TipoSala tipoVIP = new TipoSalaVIPFactory().crearTipoSala();

            // Guardamos los tipos de sala en PostgreSQL.
            tipoSalaRepositorio.guardar(tipo2D);
            tipoSalaRepositorio.guardar(tipo3D);
            tipoSalaRepositorio.guardar(tipoVIP);
        };
    }
}
