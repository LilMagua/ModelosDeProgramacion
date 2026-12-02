
package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.ProductoCatalogoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

// Permite consultar y guardar productos en PostgreSQL.
public interface ProductoCatalogoJpaRepository
        extends JpaRepository<ProductoCatalogoEntity, Long> {
}
