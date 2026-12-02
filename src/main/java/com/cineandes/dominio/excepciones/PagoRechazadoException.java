package com.cineandes.dominio.excepciones;

// Se lanza cuando la pasarela de pagos rechaza el cobro de una compra.
// La API REST la convierte en una respuesta 402.
//
// Extiende IllegalArgumentException para que los controladores MVC,
// que ya capturan IllegalArgumentException, sigan funcionando igual.
public class PagoRechazadoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
