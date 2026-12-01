
package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.CompraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

// Permite consultar y guardar compras en PostgreSQL.
public interface CompraJpaRepository extends JpaRepository<CompraEntity, Long> {
}
