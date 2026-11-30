
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.salas.Sala;

import java.util.List;
import java.util.Optional;

public interface SalaRepositorio {

    void guardar(Sala sala);

    List<Sala> listarTodas();

    Optional<Sala> buscarPorId(Long id);

    void eliminar(Long id);
}
