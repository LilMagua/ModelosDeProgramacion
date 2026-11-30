
package com.cineandes.dominio.salas;

public class Sala {

    private Long id;
    private String nombre;
    private Integer capacidad;
    private Integer filas;
    private Integer columnas;
    private TipoSala tipoSala;
    private Boolean activa;

    public Sala() {
    }

    public Sala(
            Long id,
            String nombre,
            Integer capacidad,
            Integer filas,
            Integer columnas,
            TipoSala tipoSala,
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

    public TipoSala getTipoSala() {
        return tipoSala;
    }

    public void setTipoSala(TipoSala tipoSala) {
        this.tipoSala = tipoSala;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
}
