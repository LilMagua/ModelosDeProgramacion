package com.cineandes.dominio.salas;

import java.math.BigDecimal;

public class TipoSala {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal recargoFijo;

    public TipoSala() {
    }

    public TipoSala(
            Long id,
            String nombre,
            String descripcion,
            BigDecimal recargoFijo
    ) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.recargoFijo = recargoFijo;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getRecargoFijo() {
        return recargoFijo;
    }

    public void setRecargoFijo(BigDecimal recargoFijo) {
        this.recargoFijo = recargoFijo;
    }
}