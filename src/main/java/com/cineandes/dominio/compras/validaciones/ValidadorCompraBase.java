
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;

// Implementación base para conectar los validadores.
public abstract class ValidadorCompraBase implements ValidadorCompraHandler {

    private ValidadorCompraHandler siguiente;

    @Override
    public void setSiguiente(ValidadorCompraHandler siguiente) {
        this.siguiente = siguiente;
    }

    // Ejecuta el siguiente validador cuando el actual termina correctamente.
    protected void validarSiguiente(Compra compra) {

        if (siguiente != null) {
            siguiente.validar(compra);
        }
    }
}
