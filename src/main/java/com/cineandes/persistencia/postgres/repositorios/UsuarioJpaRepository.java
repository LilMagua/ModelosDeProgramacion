// permite realizar operaciones sobre esa tabla mediante Spring Data JPA.

package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {

    // Buscar un usuario utilizando su username
    Optional<UsuarioEntity> findByUsername(String username);

}
