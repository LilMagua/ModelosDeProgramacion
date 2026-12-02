
package com.cineandes.dominio.confiteria;

import java.math.BigDecimal;

// Representa un producto básico de confitería.
public class ProductoBase implements ProductoConfiteria {

    private final String nombre;
    private final BigDecimal precio;

    public ProductoBase(String nombre, BigDecimal precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public BigDecimal getPrecio() {
        return precio;
    }
}
