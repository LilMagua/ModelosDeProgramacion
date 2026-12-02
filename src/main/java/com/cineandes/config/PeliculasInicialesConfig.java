
package com.cineandes.config;

import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.repositorios.PeliculaRepositorio;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class PeliculasInicialesConfig {

    @Order(3)  
    @Bean
    public CommandLineRunner inicializarPeliculas(
            PeliculaRepositorio peliculaRepositorio
    ) {

        return args -> {

            // Evitamos duplicar las películas al reiniciar la aplicación.
            if (!peliculaRepositorio.listarTodas().isEmpty()) {
                return;
            }

            Pelicula pelicula1 = new Pelicula(
                    null,
                    "Interestelar",
                    "Un grupo de exploradores viaja a través de un agujero de gusano para buscar un nuevo hogar para la humanidad.",
                    169,
                    "12+",
                    "Ciencia ficción",
                    "Inglés",
                    "IMAX",
                    true
            );

            Pelicula pelicula2 = new Pelicula(
                    null,
                    "El origen",
                    "Un ladrón especializado en extraer secretos del subconsciente recibe una misión para implantar una idea.",
                    148,
                    "12+",
                    "Ciencia ficción",
                    "Inglés",
                    "2D",
                    true
            );

            Pelicula pelicula3 = new Pelicula(
                    null,
                    "Coco",
                    "Un niño apasionado por la música viaja al mundo de los muertos para descubrir la historia de su familia.",
                    105,
                    "TP",
                    "Animación",
                    "Español",
                    "2D",
                    true
            );

            Pelicula pelicula4 = new Pelicula(
                    null,
                    "Avatar",
                    "Un exmarine participa en una misión en Pandora y termina involucrándose con sus habitantes.",
                    162,
                    "12+",
                    "Ciencia ficción",
                    "Inglés",
                    "3D",
                    true
            );

            // Guardamos las películas en PostgreSQL.
            peliculaRepositorio.guardar(pelicula1);
            peliculaRepositorio.guardar(pelicula2);
            peliculaRepositorio.guardar(pelicula3);
            peliculaRepositorio.guardar(pelicula4);
        };
    }
}
