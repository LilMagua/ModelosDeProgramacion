/*
¿Por qué necesitamos convertir los objetos?
Tenemos dos clases diferentes:
- Usuario: pertenece al dominio.
- UsuarioEntity: pertenece a persistencia y utiliza anotaciones JPA.
Por eso tenemos estos dos métodos:

convertirAEntidad() transforma un Usuario en UsuarioEntity para guardarlo en PostgreSQL.

convertirADominio() transforma un UsuarioEntity en Usuario para devolverlo al resto de la aplicación.

Así evitamos que los servicios y controladores tengan que conocer JPA.
*/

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

    // Recibimos el repositorio JPA mediante inyección de dependencias
    public UsuarioRepositorioPostgres(UsuarioJpaRepository repositorioJpa) {
        this.repositorioJpa = repositorioJpa;
    }

    // Guardar un usuario en PostgreSQL
    @Override
    public void guardar(Usuario usuario) {

        UsuarioEntity entidad = convertirAEntidad(usuario);

        UsuarioEntity entidadGuardada = repositorioJpa.save(entidad);

        // Devolvemos al objeto de dominio el ID generado por PostgreSQL
        usuario.setId(entidadGuardada.getId());
    }

    // Consultar todos los usuarios
    @Override
    public List<Usuario> listarTodos() {

        return repositorioJpa.findAll()
                .stream()
                .map(this::convertirADominio)
                .collect(Collectors.toList());
    }

    // Buscar un usuario por su ID
    @Override
    public Optional<Usuario> buscarPorId(Long id) {

        return repositorioJpa.findById(id)
                .map(this::convertirADominio);
    }

    // Buscar un usuario por su username
    @Override
    public Optional<Usuario> buscarPorUsername(String username) {

        return repositorioJpa.findByUsername(username)
                .map(this::convertirADominio);
    }

    // Eliminar un usuario por su ID
    @Override
    public void eliminar(Long id) {

        repositorioJpa.deleteById(id);
    }

    // Convertir un objeto del dominio en una entidad JPA
    private UsuarioEntity convertirAEntidad(Usuario usuario) {

        return new UsuarioEntity(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getUsername(),
                usuario.getContrasena(),
                usuario.getRol()
        );
    }

    // Convertir una entidad JPA en un objeto del dominio
    private Usuario convertirADominio(UsuarioEntity entidad) {

        return new Usuario(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getUsername(),
                entidad.getContrasena(),
                entidad.getRol()
        );
    }
}
