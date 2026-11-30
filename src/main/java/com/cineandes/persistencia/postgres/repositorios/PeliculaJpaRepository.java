package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.PeliculaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeliculaJpaRepository
        extends JpaRepository<PeliculaEntity, Long> {

}