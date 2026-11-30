package com.cineandes.persistencia.postgres.repositorios;

import com.cineandes.persistencia.postgres.entidades.FuncionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionJpaRepository
        extends JpaRepository<FuncionEntity, Long> {

}