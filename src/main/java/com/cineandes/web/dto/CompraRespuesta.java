
package com.cineandes.web.dto;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.compras.DetalleCompra;
import com.cineandes.dominio.compras.EstadoCompra;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Representa los datos de una compra que devolvemos desde la API.
public class CompraRespuesta {

    private Long id;
    private Long clienteId;
    private Long funcionId;
    private List<Entrada> entradas;
    private List<DetalleCompra> detalles;
    private EstadoCompra estado;
    private LocalDateTime fechaCreacion;
    private BigDecimal total;

    public CompraRespuesta(Compra compra) {
        this.id = compra.getId();
        this.clienteId = compra.getCliente().getId();
        this.funcionId = compra.getFuncion().getId();
        this.entradas = compra.getEntradas();
        this.detalles = compra.getDetalles();
        this.estado = compra.getEstado();
        this.fechaCreacion = compra.getFechaCreacion();
        this.total = compra.getTotal();
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public Long getFuncionId() {
        return funcionId;
    }

    public List<Entrada> getEntradas() {
        return entradas;
    }

    public List<DetalleCompra> getDetalles() {
        return detalles;
    }

    public EstadoCompra getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
