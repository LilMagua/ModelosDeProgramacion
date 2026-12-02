
package com.cineandes.config;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.repositorios.FuncionRepositorio;
import com.cineandes.dominio.repositorios.PeliculaRepositorio;
import com.cineandes.dominio.repositorios.SalaRepositorio;
import com.cineandes.dominio.salas.Sala;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@Configuration
public class FuncionesInicialesConfig {

    @Order(4)
    @Bean
    public CommandLineRunner inicializarFunciones(
            FuncionRepositorio funcionRepositorio,
            PeliculaRepositorio peliculaRepositorio,
            SalaRepositorio salaRepositorio
    ) {

        return args -> {

            // Evitamos duplicar las funciones al reiniciar la aplicación.
            if (!funcionRepositorio.listarTodas().isEmpty()) {
                return;
            }

            // Recuperamos las películas existentes.
            Pelicula interestelar = peliculaRepositorio.listarTodas()
                    .stream()
                    .filter(p -> p.getTitulo().equals("Interestelar"))
                    .findFirst()
                    .orElseThrow();

            Pelicula elOrigen = peliculaRepositorio.listarTodas()
                    .stream()
                    .filter(p -> p.getTitulo().equals("El origen"))
                    .findFirst()
                    .orElseThrow();

            Pelicula coco = peliculaRepositorio.listarTodas()
                    .stream()
                    .filter(p -> p.getTitulo().equals("Coco"))
                    .findFirst()
                    .orElseThrow();

            Pelicula avatar = peliculaRepositorio.listarTodas()
                    .stream()
                    .filter(p -> p.getTitulo().equals("Avatar"))
                    .findFirst()
                    .orElseThrow();

            // Recuperamos las salas existentes.
            Sala sala1 = salaRepositorio.listarTodas()
                    .stream()
                    .filter(s -> s.getNombre().equals("Sala 1"))
                    .findFirst()
                    .orElseThrow();

            Sala sala2 = salaRepositorio.listarTodas()
                    .stream()
                    .filter(s -> s.getNombre().equals("Sala 2"))
                    .findFirst()
                    .orElseThrow();

            Sala salaVIP = salaRepositorio.listarTodas()
                    .stream()
                    .filter(s -> s.getNombre().equals("Sala VIP"))
                    .findFirst()
                    .orElseThrow();

            // Utilizamos fechas futuras para las funciones.
            LocalDate fecha = LocalDate.now().plusDays(3);

            // Calculamos el próximo martes para la función VIP.
            LocalDate fechaMartes = LocalDate.now()
                    .with(TemporalAdjusters.next(DayOfWeek.TUESDAY));

            // Creamos las funciones.
            Funcion funcion1 = new Funcion(
                    null,
                    interestelar,
                    sala1,
                    LocalDateTime.of(fecha, LocalTime.of(14, 0)),
                    new BigDecimal("15000"),
                    "PROGRAMADA"
            );

            Funcion funcion2 = new Funcion(
                    null,
                    elOrigen,
                    sala2,
                    LocalDateTime.of(fecha, LocalTime.of(16, 0)),
                    new BigDecimal("18000"),
                    "PROGRAMADA"
            );

            // Coco en sala VIP queda programada para el próximo martes.
            Funcion funcion3 = new Funcion(
                    null,
                    coco,
                    salaVIP,
                    LocalDateTime.of(fechaMartes, LocalTime.of(18, 0)),
                    new BigDecimal("20000"),
                    "PROGRAMADA"
            );

            Funcion funcion4 = new Funcion(
                    null,
                    avatar,
                    sala1,
                    LocalDateTime.of(fecha.plusDays(1), LocalTime.of(19, 0)),
                    new BigDecimal("22000"),
                    "PROGRAMADA"
            );

            // Guardamos las películas en PostgreSQL.
            funcionRepositorio.guardar(funcion1);
            funcionRepositorio.guardar(funcion2);
            funcionRepositorio.guardar(funcion3);
            funcionRepositorio.guardar(funcion4);
        };
    }
}
