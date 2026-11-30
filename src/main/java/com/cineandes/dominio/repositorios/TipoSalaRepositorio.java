
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.salas.TipoSala;

import java.util.List;
import java.util.Optional;

public interface TipoSalaRepositorio {

    void guardar(TipoSala tipoSala);

    List<TipoSala> listarTodos();

    Optional<TipoSala> buscarPorId(Long id);

    void eliminar(Long id);
}
