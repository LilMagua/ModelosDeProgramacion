
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.confiteria.ProductoCatalogo;
import com.cineandes.dominio.repositorios.ProductoCatalogoRepositorio;
import com.cineandes.persistencia.postgres.entidades.ProductoCatalogoEntity;
import com.cineandes.persistencia.postgres.repositorios.ProductoCatalogoJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductoCatalogoRepositorioPostgres
        implements ProductoCatalogoRepositorio {

    private final ProductoCatalogoJpaRepository repositorio;

    public ProductoCatalogoRepositorioPostgres(
            ProductoCatalogoJpaRepository repositorio
    ) {
        this.repositorio = repositorio;
    }

    @Override
    public ProductoCatalogo guardar(ProductoCatalogo producto) {
        ProductoCatalogoEntity entidad = new ProductoCatalogoEntity(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio()
        );

        ProductoCatalogoEntity guardado = repositorio.save(entidad);

        return convertirADominio(guardado);
    }

    @Override
    public List<ProductoCatalogo> listarTodos() {
        return repositorio.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<ProductoCatalogo> buscarPorId(Long id) {
        return repositorio.findById(id)
                .map(this::convertirADominio);
    }

    private ProductoCatalogo convertirADominio(
            ProductoCatalogoEntity entidad
    ) {
        return new ProductoCatalogo(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getPrecio()
        );
    }
}
