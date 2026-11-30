package com.cineandes.persistencia.postgres.entidades;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tipos_sala")
public class TipoSalaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "recargo_porcentaje", nullable = false, precision = 5, scale = 2)
    private BigDecimal recargoPorcentaje;

    public TipoSalaEntity() {
    }

    public TipoSalaEntity(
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