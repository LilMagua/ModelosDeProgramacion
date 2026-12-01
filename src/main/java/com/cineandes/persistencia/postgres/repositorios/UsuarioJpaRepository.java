
package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Permite consultar y guardar usuarios en PostgreSQL.
public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {

    // Busca un usuario por su nombre de usuario.
    Optional<UsuarioEntity> findByUsername(String username);
}
