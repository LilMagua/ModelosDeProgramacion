package com.cineandes.dominio.excepciones;

// Se lanza cuando la petición es válida pero choca con el estado actual
// de los datos (duplicados, asiento ocupado, estado que no lo permite).
// La API REST la convierte en una respuesta 409.
//
// Extiende IllegalArgumentException para que los controladores MVC,
// que ya capturan IllegalArgumentException, sigan funcionando igual.
public class ConflictoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
