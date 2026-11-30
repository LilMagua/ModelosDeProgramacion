package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.TipoSalaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoSalaJpaRepository
        extends JpaRepository<TipoSalaEntity, Long> {

}