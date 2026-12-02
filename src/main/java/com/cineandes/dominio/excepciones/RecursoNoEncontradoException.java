package com.cineandes.dominio.excepciones;

// Se lanza cuando el recurso pedido por su identificador no existe.
// La API REST la convierte en una respuesta 404.
//
// Extiende IllegalArgumentException para que los controladores MVC,
// que ya capturan IllegalArgumentException, sigan funcionando igual.
public class RecursoNoEncontradoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
