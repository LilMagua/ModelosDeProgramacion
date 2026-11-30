// Es un contrato que dice qué operaciones podemos realizar con los usuarios.

package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.usuarios.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio {

    void guardar(Usuario usuario);

    List<Usuario> listarTodos();

    Optional<Usuario> buscarPorId(Long id);

    Optional<Usuario> buscarPorUsername(String username);

    void eliminar(Long id);

}
