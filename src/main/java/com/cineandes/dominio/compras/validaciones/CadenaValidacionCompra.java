
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;

// Construye y ejecuta la cadena de validaciones de una compra.
public class CadenaValidacionCompra {

    private final ValidadorCompraHandler primerValidador;

    public CadenaValidacionCompra(
            DisponibilidadAsientos disponibilidadAsientos) {

        // Crear los validadores.
        ValidadorCompra validadorCompra = new ValidadorCompra();
        ValidadorFuncion validadorFuncion = new ValidadorFuncion();
        ValidadorCantidadEntradas validadorCantidad =
                new ValidadorCantidadEntradas();
        ValidadorDisponibilidadAsientos validadorAsientos =
                new ValidadorDisponibilidadAsientos(disponibilidadAsientos);
        ValidadorEdad validadorEdad = new ValidadorEdad();

        // Conectar los validadores en el orden de ejecución.
        validadorCompra.setSiguiente(validadorFuncion);
        validadorFuncion.setSiguiente(validadorCantidad);
        validadorCantidad.setSiguiente(validadorAsientos);
        validadorAsientos.setSiguiente(validadorEdad);

        // Guardar el primer elemento de la cadena.
        this.primerValidador = validadorCompra;
    }

    // Ejecuta todas las validaciones consecutivamente.
    public void validar(Compra compra) {
        primerValidador.validar(compra);
    }
}
