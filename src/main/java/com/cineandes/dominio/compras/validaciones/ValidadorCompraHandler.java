
package com.cineandes.dominio.compras.validaciones;

import com.cineandes.dominio.compras.Compra;

// Define un elemento de la cadena de validaciones.
public interface ValidadorCompraHandler {

    void setSiguiente(ValidadorCompraHandler siguiente);

    void validar(Compra compra);
}
