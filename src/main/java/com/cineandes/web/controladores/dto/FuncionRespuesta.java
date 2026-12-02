package com.cineandes.web.dto;

import com.cineandes.dominio.funciones.Funcion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Representa los datos de una función que devolvemos desde la API.
public class FuncionRespuesta {

    private Long id;
    private String pelicula;
    private String sala;
    private String tipoSala;
    private LocalDateTime fechaHora;
    private BigDecimal precioBase;
    private String estado;
    private List<String> sillasDisponibles;

    public FuncionRespuesta(Funcion funcion, List<String> sillasDisponibles) {

        this.id = funcion.getId();
        this.pelicula = funcion.getPelicula().getTitulo();
        this.sala = funcion.getSala().getNombre();
        this.tipoSala = funcion.getSala().getTipoSala().getNombre();
        this.fechaHora = funcion.getFechaHora();
        this.precioBase = funcion.getPrecioBase();
        this.estado = funcion.getEstado();
        this.sillasDisponibles = sillasDisponibles;
    }

    public Long getId() {
        return id;
    }

    public String getPelicula() {
        return pelicula;
    }

    public String getSala() {
        return sala;
    }

    public String getTipoSala() {
        return tipoSala;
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

    public List<String> getSillasDisponibles() {
        return sillasDisponibles;
    }
}