
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.repositorios.FuncionRepositorio;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.dominio.salas.TipoSala;

import com.cineandes.persistencia.postgres.entidades.FuncionEntity;
import com.cineandes.persistencia.postgres.entidades.PeliculaEntity;
import com.cineandes.persistencia.postgres.entidades.SalaEntity;
import com.cineandes.persistencia.postgres.entidades.TipoSalaEntity;

import com.cineandes.persistencia.postgres.repositorios.FuncionJpaRepository;
import com.cineandes.persistencia.postgres.repositorios.PeliculaJpaRepository;
import com.cineandes.persistencia.postgres.repositorios.SalaJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class FuncionRepositorioPostgres implements FuncionRepositorio {

    private final FuncionJpaRepository funcionJpaRepository;
    private final PeliculaJpaRepository peliculaJpaRepository;
    private final SalaJpaRepository salaJpaRepository;

    public FuncionRepositorioPostgres(
            FuncionJpaRepository funcionJpaRepository,
            PeliculaJpaRepository peliculaJpaRepository,
            SalaJpaRepository salaJpaRepository
    ) {
        this.funcionJpaRepository = funcionJpaRepository;
        this.peliculaJpaRepository = peliculaJpaRepository;
        this.salaJpaRepository = salaJpaRepository;
    }

    @Override
    public void guardar(Funcion funcion) {

        FuncionEntity entidad = convertirAEntidad(funcion);

        FuncionEntity entidadGuardada = funcionJpaRepository.save(entidad);

        funcion.setId(entidadGuardada.getId());
    }

    @Override
    public List<Funcion> listarTodas() {

        return funcionJpaRepository.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<Funcion> buscarPorId(Long id) {

        return funcionJpaRepository.findById(id)
                .map(this::convertirADominio);
    }

    @Override
    public void eliminar(Long id) {

        funcionJpaRepository.deleteById(id);
    }

    private FuncionEntity convertirAEntidad(Funcion funcion) {

        FuncionEntity entidad = new FuncionEntity();

        entidad.setId(funcion.getId());
        entidad.setFechaHora(funcion.getFechaHora());
        entidad.setPrecioBase(funcion.getPrecioBase());
        entidad.setEstado(funcion.getEstado());

        PeliculaEntity peliculaEntity = peliculaJpaRepository
                .findById(funcion.getPelicula().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("La película no existe")
                );

        SalaEntity salaEntity = salaJpaRepository
                .findById(funcion.getSala().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("La sala no existe")
                );

        entidad.setPelicula(peliculaEntity);
        entidad.setSala(salaEntity);

        return entidad;
    }

    private Funcion convertirADominio(FuncionEntity entidad) {

        PeliculaEntity peliculaEntity = entidad.getPelicula();

        Pelicula pelicula = new Pelicula(
                peliculaEntity.getId(),
                peliculaEntity.getTitulo(),
                peliculaEntity.getSinopsis(),
                peliculaEntity.getDuracionMinutos(),
                peliculaEntity.getClasificacion(),
                peliculaEntity.getGenero(),
                peliculaEntity.getIdioma(),
                peliculaEntity.getFormato(),
                peliculaEntity.getActiva()
        );

        SalaEntity salaEntity = entidad.getSala();

        TipoSalaEntity tipoSalaEntity = salaEntity.getTipoSala();

        TipoSala tipoSala = new TipoSala(
                tipoSalaEntity.getId(),
                tipoSalaEntity.getNombre(),
                tipoSalaEntity.getDescripcion(),
                tipoSalaEntity.getRecargoPorcentaje()
        );

        Sala sala = new Sala(
                salaEntity.getId(),
                salaEntity.getNombre(),
                salaEntity.getCapacidad(),
                salaEntity.getFilas(),
                salaEntity.getColumnas(),
                tipoSala,
                salaEntity.getActiva()
        );

        return new Funcion(
                entidad.getId(),
                pelicula,
                sala,
                entidad.getFechaHora(),
                entidad.getPrecioBase(),
                entidad.getEstado()
        );
    }
}
