
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.funciones.Funcion;

import java.util.List;
import java.util.Optional;

public interface FuncionRepositorio {

    void guardar(Funcion funcion);

    List<Funcion> listarTodas();

    Optional<Funcion> buscarPorId(Long id);

    void eliminar(Long id);
}
