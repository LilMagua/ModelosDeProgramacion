
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.repositorios.UsuarioRepositorio;
import com.cineandes.dominio.usuarios.Usuario;
import com.cineandes.persistencia.postgres.entidades.UsuarioEntity;
import com.cineandes.persistencia.postgres.repositorios.UsuarioJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class UsuarioRepositorioPostgres implements UsuarioRepositorio {

    private final UsuarioJpaRepository repositorioJpa;

    public UsuarioRepositorioPostgres(UsuarioJpaRepository repositorioJpa) {
        this.repositorioJpa = repositorioJpa;
    }

    @Override
    public void guardar(Usuario usuario) {
        UsuarioEntity entidad = convertirAEntidad(usuario);

        UsuarioEntity entidadGuardada = repositorioJpa.save(entidad);

        usuario.setId(entidadGuardada.getId());
    }

    @Override
    public List<Usuario> listarTodos() {
        return repositorioJpa.findAll()
                .stream()
                .map(this::convertirADominio)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repositorioJpa.findById(id)
                .map(this::convertirADominio);
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return repositorioJpa.findByUsername(username)
                .map(this::convertirADominio);
    }

    @Override
    public void eliminar(Long id) {
        repositorioJpa.deleteById(id);
    }

    private UsuarioEntity convertirAEntidad(Usuario usuario) {
        return new UsuarioEntity(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername(),
                usuario.getContrasena(),
                usuario.getRol(),
                usuario.getEdad(),
                usuario.getTipoCliente()
        );
    }

    private Usuario convertirADominio(UsuarioEntity entidad) {
        return new Usuario(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getUsername(),
                entidad.getContrasena(),
                entidad.getRol(),
                entidad.getEdad(),
                entidad.getTipoCliente()
        );
    }
}
