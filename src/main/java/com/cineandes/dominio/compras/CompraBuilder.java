
package com.cineandes.dominio.compras;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.usuarios.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Construye una compra paso a paso utilizando el patrón Builder.
public class CompraBuilder {

    private Usuario cliente;
    private Funcion funcion;
    private List<Entrada> entradas = new ArrayList<>();
    private List<DetalleCompra> detalles = new ArrayList<>();
    private EstadoCompra estado;

    public CompraBuilder cliente(Usuario cliente) {
        this.cliente = cliente;
        return this;
    }

    public CompraBuilder funcion(Funcion funcion) {
        this.funcion = funcion;
        return this;
    }

    public CompraBuilder entradas(List<Entrada> entradas) {
        this.entradas = entradas;
        return this;
    }

    public CompraBuilder detalles(List<DetalleCompra> detalles) {
        this.detalles = detalles;
        return this;
    }

    public CompraBuilder estado(EstadoCompra estado) {
        this.estado = estado;
        return this;
    }

    // Construye la compra y calcula su total.
    public Compra construir() {

        Compra compra = new Compra(
                null,
                cliente,
                funcion,
                entradas,
                detalles,
                estado,
                LocalDateTime.now(),
                null
        );

        compra.calcularTotal();

        return compra;
    }
}
