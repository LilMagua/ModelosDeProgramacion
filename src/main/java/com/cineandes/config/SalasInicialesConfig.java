
package com.cineandes.config;

import com.cineandes.dominio.repositorios.SalaRepositorio;
import com.cineandes.dominio.repositorios.TipoSalaRepositorio;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.dominio.salas.TipoSala;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class SalasInicialesConfig {

    @Bean
    @Order(2)
    public CommandLineRunner inicializarSalas(
            SalaRepositorio salaRepositorio,
            TipoSalaRepositorio tipoSalaRepositorio
    ) {

        return args -> {

            if (!salaRepositorio.listarTodas().isEmpty()) {
                return;
            }

            TipoSala tipo2D = tipoSalaRepositorio.listarTodos()
                    .stream()
                    .filter(tipo -> tipo.getNombre().equals("2D"))
                    .findFirst()
                    .orElseThrow();

            TipoSala tipo3D = tipoSalaRepositorio.listarTodos()
                    .stream()
                    .filter(tipo -> tipo.getNombre().equals("3D"))
                    .findFirst()
                    .orElseThrow();

            TipoSala tipoVIP = tipoSalaRepositorio.listarTodos()
                    .stream()
                    .filter(tipo -> tipo.getNombre().equals("VIP"))
                    .findFirst()
                    .orElseThrow();

            Sala sala1 = new Sala(
                    null, "Sala 1", 100, 10, 10, tipo2D, true
            );

            Sala sala2 = new Sala(
                    null, "Sala 2", 80, 8, 10, tipo3D, true
            );

            Sala salaVIP = new Sala(
                    null, "Sala VIP", 30, 5, 6, tipoVIP, true
            );

            salaRepositorio.guardar(sala1);
            salaRepositorio.guardar(sala2);
            salaRepositorio.guardar(salaVIP);
        };
    }
}
