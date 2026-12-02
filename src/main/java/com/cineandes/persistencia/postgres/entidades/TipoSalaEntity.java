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

    @Column(name = "recargo_fijo", nullable = false, precision = 12, scale = 2)
    private BigDecimal recargoFijo;

    public TipoSalaEntity() {
    }

    public TipoSalaEntity(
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