
package com.cineandes.dominio.salas;

import java.math.BigDecimal;

public class TipoSala {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal recargoPorcentaje;

    public TipoSala() {
    }

    public TipoSala(
            Long id,
            String nombre,
            String descripcion,
            BigDecimal recargoPorcentaje
    ) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.recargoPorcentaje = recargoPorcentaje;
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

    public BigDecimal getRecargoPorcentaje() {
        return recargoPorcentaje;
    }

    public void setRecargoPorcentaje(BigDecimal recargoPorcentaje) {
        this.recargoPorcentaje = recargoPorcentaje;
    }
}
