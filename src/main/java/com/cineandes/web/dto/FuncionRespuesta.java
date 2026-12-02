
package com.cineandes.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.cineandes.dominio.funciones.Funcion;

public class FuncionRespuesta {

    private Long id;

    private Long peliculaId;
    private String peliculaTitulo;
    private String pelicula;

    private Long salaId;
    private String salaNombre;
    private String sala;
    private String tipoSala;

    private LocalDateTime fechaHora;
    private BigDecimal precioBase;
    private String estado;

    private List<String> sillasDisponibles;

    public FuncionRespuesta(
            Funcion funcion,
            List<String> sillasDisponibles
    ) {

        this.id = funcion.getId();

        this.peliculaId = funcion.getPelicula().getId();
        this.peliculaTitulo = funcion.getPelicula().getTitulo();
        this.pelicula = funcion.getPelicula().getTitulo();

        this.salaId = funcion.getSala().getId();
        this.salaNombre = funcion.getSala().getNombre();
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

    public Long getPeliculaId() {
        return peliculaId;
    }

    public String getPeliculaTitulo() {
        return peliculaTitulo;
    }

    public String getPelicula() {
        return pelicula;
    }

    public Long getSalaId() {
        return salaId;
    }

    public String getSalaNombre() {
        return salaNombre;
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
