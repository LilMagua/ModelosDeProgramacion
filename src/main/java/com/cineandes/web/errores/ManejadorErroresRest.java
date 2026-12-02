package com.cineandes.web.errores;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.excepciones.PagoRechazadoException;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;

// Convierte las excepciones de la API REST en respuestas HTTP con el
// formato {"error": "mensaje"}.
//
// Solo afecta a los controladores @RestController.
@RestControllerAdvice(annotations = RestController.class)
public class ManejadorErroresRest {

    // 404: el recurso pedido en la URL no existe.
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarNoEncontrado(
            RecursoNoEncontradoException e
    ) {
        return construirRespuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 409: la petición choca con el estado actual de los datos.
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, String>> manejarConflicto(
            ConflictoException e
    ) {
        return construirRespuesta(HttpStatus.CONFLICT, e.getMessage());
    }

    // 402: la pasarela de pagos rechazó el cobro.
    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<Map<String, String>> manejarPagoRechazado(
            PagoRechazadoException e
    ) {
        return construirRespuesta(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }

    // 400: datos inválidos o reglas de negocio incumplidas.
    // Spring usa el manejador más específico, por eso las tres
    // excepciones anteriores no llegan aquí.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarDatosInvalidos(
            IllegalArgumentException e
    ) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 400: el cuerpo no es un JSON válido o tiene un valor que no encaja
    // (por ejemplo, un rol que no existe).
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> manejarJsonInvalido(
            HttpMessageNotReadableException e
    ) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido"
        );
    }

    // 400: un parámetro de la URL tiene un tipo incorrecto
    // (por ejemplo, /api/usuarios/abc).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> manejarTipoInvalido(
            MethodArgumentTypeMismatchException e
    ) {
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El valor del parámetro '" + e.getName() + "' no es válido"
        );
    }

    // Construir la respuesta con el formato {"error": "..."}.
    private ResponseEntity<Map<String, String>> construirRespuesta(
            HttpStatus estado,
            String mensaje
    ) {
        String texto = (mensaje != null) ? mensaje : "Petición no válida";

        return ResponseEntity
                .status(estado)
                .body(Map.of("error", texto));
    }
}
