
package com.cineandes.dominio.confiteria;

import java.math.BigDecimal;

// Permite agregar elementos a un producto existente.
public abstract class DecoradorProducto implements ProductoConfiteria {

    protected final ProductoConfiteria producto;

    public DecoradorProducto(ProductoConfiteria producto) {
        this.producto = producto;
    }

    @Override
    public String getNombre() {
        return producto.getNombre();
    }

    @Override
    public BigDecimal getPrecio() {
        return producto.getPrecio();
    }
}
