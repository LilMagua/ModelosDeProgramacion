
package com.cineandes.servicios;

import com.cineandes.dominio.confiteria.ProductoCatalogo;
import com.cineandes.dominio.repositorios.ProductoCatalogoRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoCatalogoServicio {

    private final ProductoCatalogoRepositorio repositorio;

    public ProductoCatalogoServicio(
            ProductoCatalogoRepositorio repositorio
    ) {
        this.repositorio = repositorio;
    }

    public List<ProductoCatalogo> listarTodos() {
        return repositorio.listarTodos();
    }

    public Optional<ProductoCatalogo> buscarPorId(Long id) {
        return repositorio.buscarPorId(id);
    }
}
