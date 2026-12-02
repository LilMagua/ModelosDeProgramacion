
package com.cineandes.web.dto;

import com.cineandes.dominio.compras.DetalleCompra;

import java.util.List;

// Representa los datos recibidos para crear una compra.
public class CompraRequest {

    private Long clienteId;
    private Long funcionId;
    private List<String> asientos;
    private List<DetalleCompra> detalles;

    public CompraRequest() {
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getFuncionId() {
        return funcionId;
    }

    public void setFuncionId(Long funcionId) {
        this.funcionId = funcionId;
    }

    public List<String> getAsientos() {
        return asientos;
    }

    public void setAsientos(List<String> asientos) {
        this.asientos = asientos;
    }

    public List<DetalleCompra> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCompra> detalles) {
        this.detalles = detalles;
    }
}
