package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.SalaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaJpaRepository
        extends JpaRepository<SalaEntity, Long> {

}