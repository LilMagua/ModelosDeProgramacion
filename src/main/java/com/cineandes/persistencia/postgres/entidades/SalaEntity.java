package com.cineandes.persistencia.postgres.entidades;

import jakarta.persistence.*;

@Entity
@Table(name = "salas")
public class SalaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "capacidad", nullable = false)
    private Integer capacidad;

    @Column(name = "filas", nullable = false)
    private Integer filas;

    @Column(name = "columnas", nullable = false)
    private Integer columnas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_sala_id", nullable = false)
    private TipoSalaEntity tipoSala;

    @Column(name = "activa", nullable = false)
    private Boolean activa;

    public SalaEntity() {
    }

    public SalaEntity(
            Long id,
            String nombre,
            Integer capacidad,
            Integer filas,
            Integer columnas,
            TipoSalaEntity tipoSala,
            Boolean activa
    ) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.filas = filas;
        this.columnas = columnas;
        this.tipoSala = tipoSala;
        this.activa = activa;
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

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public Integer getFilas() {
        return filas;
    }

    public void setFilas(Integer filas) {
        this.filas = filas;
    }

    public Integer getColumnas() {
        return columnas;
    }

    public void setColumnas(Integer columnas) {
        this.columnas = columnas;
    }

    public TipoSalaEntity getTipoSala() {
        return tipoSala;
    }

    public void setTipoSala(TipoSalaEntity tipoSala) {
        this.tipoSala = tipoSala;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
}