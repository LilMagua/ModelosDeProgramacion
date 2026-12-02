
package com.cineandes.dominio.repositorios;

import com.cineandes.dominio.confiteria.ProductoCatalogo;

import java.util.List;
import java.util.Optional;

// Define las operaciones para trabajar con el catálogo de productos.
public interface ProductoCatalogoRepositorio {

    ProductoCatalogo guardar(ProductoCatalogo producto);

    List<ProductoCatalogo> listarTodos();

    Optional<ProductoCatalogo> buscarPorId(Long id);
}
