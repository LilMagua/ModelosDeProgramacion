
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.repositorios.TipoSalaRepositorio;
import com.cineandes.dominio.salas.TipoSala;
import com.cineandes.persistencia.postgres.entidades.TipoSalaEntity;
import com.cineandes.persistencia.postgres.repositorios.TipoSalaJpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TipoSalaRepositorioPostgres implements TipoSalaRepositorio {

    private final TipoSalaJpaRepository tipoSalaJpaRepository;

    public TipoSalaRepositorioPostgres(
            TipoSalaJpaRepository tipoSalaJpaRepository
    ) {
        this.tipoSalaJpaRepository = tipoSalaJpaRepository;
    }

    @Override
    public void guardar(TipoSala tipoSala) {

        TipoSalaEntity entidad = convertirAEntidad(tipoSala);

        TipoSalaEntity entidadGuardada = tipoSalaJpaRepository.save(entidad);

        tipoSala.setId(entidadGuardada.getId());
    }

    @Override
    public List<TipoSala> listarTodos() {

        return tipoSalaJpaRepository.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<TipoSala> buscarPorId(Long id) {

        return tipoSalaJpaRepository.findById(id)
                .map(this::convertirADominio);
    }

    @Override
    public void eliminar(Long id) {

        tipoSalaJpaRepository.deleteById(id);
    }

    private TipoSalaEntity convertirAEntidad(TipoSala tipoSala) {

        TipoSalaEntity entidad = new TipoSalaEntity();

        entidad.setId(tipoSala.getId());
        entidad.setNombre(tipoSala.getNombre());
        entidad.setDescripcion(tipoSala.getDescripcion());
        entidad.setRecargoPorcentaje(tipoSala.getRecargoPorcentaje());

        return entidad;
    }

    private TipoSala convertirADominio(TipoSalaEntity entidad) {

        return new TipoSala(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getRecargoPorcentaje()
        );
    }
}
