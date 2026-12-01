
package com.cineandes.dominio.compras;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.usuarios.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Representa una compra realizada por un cliente para una única función.
public class Compra {

    private Long id;
    private Usuario cliente;
    private Funcion funcion;
    private List<Entrada> entradas;
    private List<DetalleCompra> detalles;
    private EstadoCompra estado;
    private TipoCliente tipoCliente;
    private LocalDateTime fechaCreacion;
    private BigDecimal total;
    private Integer edadCliente;

    public Compra() {
        this.entradas = new ArrayList<>();
        this.detalles = new ArrayList<>();
    }

    public Compra(Long id, Usuario cliente, Funcion funcion,
                  List<Entrada> entradas, List<DetalleCompra> detalles,
                  EstadoCompra estado, TipoCliente tipoCliente,
                  LocalDateTime fechaCreacion, BigDecimal total,
                  Integer edadCliente) {

        this.id = id;
        this.cliente = cliente;
        this.funcion = funcion;
        this.entradas = entradas;
        this.detalles = detalles;
        this.estado = estado;
        this.tipoCliente = tipoCliente;
        this.fechaCreacion = fechaCreacion;
        this.total = total;
        this.edadCliente = edadCliente;
    }

    // Calcula el total sumando las entradas y los productos de confitería.
    public BigDecimal calcularTotal() {

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalConfiteria = BigDecimal.ZERO;

        for (Entrada entrada : entradas) {
            totalEntradas = totalEntradas.add(entrada.getPrecio());
        }

        for (DetalleCompra detalle : detalles) {
            totalConfiteria = totalConfiteria.add(detalle.getSubtotal());
        }

        this.total = totalEntradas.add(totalConfiteria);

        return this.total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public void setFuncion(Funcion funcion) {
        this.funcion = funcion;
    }

    public List<Entrada> getEntradas() {
        return entradas;
    }

    public void setEntradas(List<Entrada> entradas) {
        this.entradas = entradas;
    }

    public List<DetalleCompra> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleCompra> detalles) {
        this.detalles = detalles;
    }

    public EstadoCompra getEstado() {
        return estado;
    }

    public void setEstado(EstadoCompra estado) {
        this.estado = estado;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Integer getEdadCliente() {
        return edadCliente;
    }

    public void setEdadCliente(Integer edadCliente) {
        this.edadCliente = edadCliente;
    }
}
