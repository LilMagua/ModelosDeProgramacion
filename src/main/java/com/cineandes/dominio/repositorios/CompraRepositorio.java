
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.compras.Compra;

import java.util.List;
import java.util.Optional;

// Define las operaciones disponibles para trabajar con compras.
public interface CompraRepositorio {

    void guardar(Compra compra);

    List<Compra> listarTodas();

    Optional<Compra> buscarPorId(Long id);
}
