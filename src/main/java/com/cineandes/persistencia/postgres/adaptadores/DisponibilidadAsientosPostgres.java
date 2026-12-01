
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.compras.validaciones.DisponibilidadAsientos;
import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.persistencia.postgres.entidades.EntradaEntity;
import com.cineandes.persistencia.postgres.repositorios.EntradaJpaRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Consulta en PostgreSQL los asientos ocupados de una función.
@Component
@Transactional(readOnly = true)
public class DisponibilidadAsientosPostgres implements DisponibilidadAsientos {

    private final EntradaJpaRepository entradaJpaRepository;

    public DisponibilidadAsientosPostgres(
            EntradaJpaRepository entradaJpaRepository
    ) {
        this.entradaJpaRepository = entradaJpaRepository;
    }

    @Override
    public Set<String> obtenerAsientosOcupados(Funcion funcion) {

        List<EntradaEntity> entradas =
                entradaJpaRepository.findByCompra_Funcion_IdAndCompra_EstadoNot(
                        funcion.getId(),
                        "CANCELADA"
                );

        return entradas.stream()
                .map(EntradaEntity::getCodigoAsiento)
                .collect(Collectors.toSet());
    }
}
