
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.peliculas.Pelicula;

import java.util.List;
import java.util.Optional;

public interface PeliculaRepositorio {

    void guardar(Pelicula pelicula);

    List<Pelicula> listarTodas();

    Optional<Pelicula> buscarPorId(Long id);

    void eliminar(Long id);
}
