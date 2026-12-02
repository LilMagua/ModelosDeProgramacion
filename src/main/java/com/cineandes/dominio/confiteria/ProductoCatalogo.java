
package com.cineandes.dominio.confiteria;

import java.math.BigDecimal;

// Representa un producto guardado en el catálogo.
public class ProductoCatalogo {

    private Long id;
    private String nombre;
    private BigDecimal precio;

    public ProductoCatalogo() {
    }

    public ProductoCatalogo(Long id, String nombre, BigDecimal precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
