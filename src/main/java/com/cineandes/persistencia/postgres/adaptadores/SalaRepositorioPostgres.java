
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.repositorios.SalaRepositorio;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.dominio.salas.TipoSala;

import com.cineandes.persistencia.postgres.entidades.SalaEntity;
import com.cineandes.persistencia.postgres.entidades.TipoSalaEntity;

import com.cineandes.persistencia.postgres.repositorios.SalaJpaRepository;
import com.cineandes.persistencia.postgres.repositorios.TipoSalaJpaRepository;

import org.springframework.stereotype.Repository;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class SalaRepositorioPostgres implements SalaRepositorio {

    private final SalaJpaRepository salaJpaRepository;
    private final TipoSalaJpaRepository tipoSalaJpaRepository;

    public SalaRepositorioPostgres(
            SalaJpaRepository salaJpaRepository,
            TipoSalaJpaRepository tipoSalaJpaRepository
    ) {
        this.salaJpaRepository = salaJpaRepository;
        this.tipoSalaJpaRepository = tipoSalaJpaRepository;
    }

    @Override
    public void guardar(Sala sala) {

        SalaEntity entidad = convertirAEntidad(sala);

        SalaEntity entidadGuardada = salaJpaRepository.save(entidad);

        sala.setId(entidadGuardada.getId());
    }

    @Override
    public List<Sala> listarTodas() {

        return salaJpaRepository.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<Sala> buscarPorId(Long id) {

        return salaJpaRepository.findById(id)
                .map(this::convertirADominio);
    }

    @Override
    public void eliminar(Long id) {

        salaJpaRepository.deleteById(id);
    }

    private SalaEntity convertirAEntidad(Sala sala) {

        SalaEntity entidad = new SalaEntity();

        entidad.setId(sala.getId());
        entidad.setNombre(sala.getNombre());
        entidad.setCapacidad(sala.getCapacidad());
        entidad.setFilas(sala.getFilas());
        entidad.setColumnas(sala.getColumnas());
        entidad.setActiva(sala.getActiva());

        TipoSalaEntity tipoSalaEntity = tipoSalaJpaRepository
                .findById(sala.getTipoSala().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("El tipo de sala no existe")
                );

        entidad.setTipoSala(tipoSalaEntity);

        return entidad;
    }

    private Sala convertirADominio(SalaEntity entidad) {

        TipoSalaEntity tipoSalaEntity = entidad.getTipoSala();

        TipoSala tipoSala = new TipoSala(
                tipoSalaEntity.getId(),
                tipoSalaEntity.getNombre(),
                tipoSalaEntity.getDescripcion(),
                tipoSalaEntity.getRecargoPorcentaje()
        );

        return new Sala(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getCapacidad(),
                entidad.getFilas(),
                entidad.getColumnas(),
                tipoSala,
                entidad.getActiva()
        );
    }
}
