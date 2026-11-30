
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.repositorios.PeliculaRepositorio;
import com.cineandes.persistencia.postgres.entidades.PeliculaEntity;
import com.cineandes.persistencia.postgres.repositorios.PeliculaJpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PeliculaRepositorioPostgres implements PeliculaRepositorio {

    private final PeliculaJpaRepository peliculaJpaRepository;

    public PeliculaRepositorioPostgres(
            PeliculaJpaRepository peliculaJpaRepository
    ) {
        this.peliculaJpaRepository = peliculaJpaRepository;
    }

    @Override
    public void guardar(Pelicula pelicula) {

        PeliculaEntity entidad = convertirAEntidad(pelicula);

        PeliculaEntity entidadGuardada = peliculaJpaRepository.save(entidad);

        pelicula.setId(entidadGuardada.getId());
    }

    @Override
    public List<Pelicula> listarTodas() {

        return peliculaJpaRepository.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<Pelicula> buscarPorId(Long id) {

        return peliculaJpaRepository.findById(id)
                .map(this::convertirADominio);
    }

    @Override
    public void eliminar(Long id) {

        peliculaJpaRepository.deleteById(id);
    }

    private PeliculaEntity convertirAEntidad(Pelicula pelicula) {

        PeliculaEntity entidad = new PeliculaEntity();

        entidad.setId(pelicula.getId());
        entidad.setTitulo(pelicula.getTitulo());
        entidad.setSinopsis(pelicula.getSinopsis());
        entidad.setDuracionMinutos(pelicula.getDuracionMinutos());
        entidad.setClasificacion(pelicula.getClasificacion());
        entidad.setGenero(pelicula.getGenero());
        entidad.setIdioma(pelicula.getIdioma());
        entidad.setFormato(pelicula.getFormato());
        entidad.setActiva(pelicula.getActiva());

        return entidad;
    }

    private Pelicula convertirADominio(PeliculaEntity entidad) {

        return new Pelicula(
                entidad.getId(),
                entidad.getTitulo(),
                entidad.getSinopsis(),
                entidad.getDuracionMinutos(),
                entidad.getClasificacion(),
                entidad.getGenero(),
                entidad.getIdioma(),
                entidad.getFormato(),
                entidad.getActiva()
        );
    }
}
