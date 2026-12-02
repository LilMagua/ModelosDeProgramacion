
package com.cineandes.dominio.confiteria;

import java.math.BigDecimal;

// Agrega un producto adicional a otro producto.
public class ProductoAdicional extends DecoradorProducto {

    private final String nombreAdicional;
    private final BigDecimal precioAdicional;

    public ProductoAdicional(
            ProductoConfiteria producto,
            String nombreAdicional,
            BigDecimal precioAdicional
    ) {
        super(producto);
        this.nombreAdicional = nombreAdicional;
        this.precioAdicional = precioAdicional;
    }

    @Override
    public String getNombre() {
        return producto.getNombre() + " + " + nombreAdicional;
    }

    @Override
    public BigDecimal getPrecio() {
        return producto.getPrecio().add(precioAdicional);
    }
}
