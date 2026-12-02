package com.cineandes.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.cineandes.dominio.funciones.Funcion;

public class FuncionRespuesta {

    private Long id;
    private Long peliculaId;
    private String peliculaTitulo;
    private Long salaId;
    private String salaNombre;
    private LocalDateTime fechaHora;
    private BigDecimal precioBase;
    private String estado;

    public FuncionRespuesta(Funcion funcion) {
        this.id = funcion.getId();
        this.peliculaId = funcion.getPelicula().getId();
        this.peliculaTitulo = funcion.getPelicula().getTitulo();
        this.salaId = funcion.getSala().getId();
        this.salaNombre = funcion.getSala().getNombre();
        this.fechaHora = funcion.getFechaHora();
        this.precioBase = funcion.getPrecioBase();
        this.estado = funcion.getEstado();
    }

    public Long getId() {
        return id;
    }

    public Long getPeliculaId() {
        return peliculaId;
    }

    public String getPeliculaTitulo() {
        return peliculaTitulo;
    }

    public Long getSalaId() {
        return salaId;
    }

    public String getSalaNombre() {
        return salaNombre;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public String getEstado() {
        return estado;
    }
}