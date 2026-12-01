
package com.cineandes.dominio.compras;

import java.math.BigDecimal;

// Representa una entrada para un asiento específico.
public class Entrada {

    private Long id;
    private String codigoAsiento;
    private BigDecimal precio;

    public Entrada() {
    }

    public Entrada(Long id, String codigoAsiento, BigDecimal precio) {
        this.id = id;
        this.codigoAsiento = codigoAsiento;
        this.precio = precio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoAsiento() {
        return codigoAsiento;
    }

    public void setCodigoAsiento(String codigoAsiento) {
        this.codigoAsiento = codigoAsiento;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

}
