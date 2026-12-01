
package com.cineandes.persistencia.postgres.entidades;

import jakarta.persistence.*;

import java.math.BigDecimal;

// Representa una entrada asociada a una compra.
@Entity
@Table(name = "entradas")
public class EntradaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id", nullable = false)
    private CompraEntity compra;

    @Column(name = "codigo_asiento", nullable = false, length = 10)
    private String codigoAsiento;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    public EntradaEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CompraEntity getCompra() {
        return compra;
    }

    public void setCompra(CompraEntity compra) {
        this.compra = compra;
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
