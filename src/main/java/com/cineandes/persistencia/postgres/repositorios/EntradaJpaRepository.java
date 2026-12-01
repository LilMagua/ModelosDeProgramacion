
package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.EntradaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Permite consultar y guardar entradas en PostgreSQL.
public interface EntradaJpaRepository extends JpaRepository<EntradaEntity, Long> {

    // Busca las entradas que pertenecen a una compra específica.
    List<EntradaEntity> findByCompra_Id(Long compraId);

    // Busca las entradas de una función cuyas compras no estén canceladas.
    List<EntradaEntity> findByCompra_Funcion_IdAndCompra_EstadoNot(
            Long funcionId,
            String estado
    );
}
