
package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.DetalleCompraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Permite consultar y guardar detalles de compra en PostgreSQL.
public interface DetalleCompraJpaRepository extends JpaRepository<DetalleCompraEntity, Long> {

    // Busca los detalles que pertenecen a una compra específica.
    List<DetalleCompraEntity> findByCompra_Id(Long compraId);
}
