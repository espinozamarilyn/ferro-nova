
package com.ferreteria.apiferreteria.config;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.generic.ResponseGeneric;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER =
        Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseGeneric> handleValidation(
            MethodArgumentNotValidException exception) {

        ResponseGeneric response = new ResponseGeneric();

        exception.getBindingResult().getFieldErrors()
            .forEach(error ->
                response.addMessage(error.getDefaultMessage())
            );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ResponseGeneric> handleStatus(
            ResponseStatusException exception) {

        HttpStatusCode status = exception.getStatusCode();

        ResponseGeneric response = new ResponseGeneric();

        response.addMessage(
            exception.getReason() != null
                ? exception.getReason()
                : "La operación no pudo realizarse."
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseGeneric> handleDataIntegrity(
            DataIntegrityViolationException exception) {

        ResponseGeneric response = new ResponseGeneric();

        response.addMessage(
            "No se pudo completar la operación porque existe una restricción de datos."
        );

        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseGeneric> handleAccessDenied(
            AccessDeniedException exception) {

        ResponseGeneric response = new ResponseGeneric();

        response.addMessage(
            "No tienes permisos para realizar esta operación."
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseGeneric> handleGeneral(
            Exception exception) {

        LOGGER.log(Level.SEVERE, "Error interno del servidor", exception);

        ResponseGeneric response = new ResponseGeneric();

        response.addMessage(
            "Ocurrió un error interno en el servidor."
        );

        return ResponseEntity.internalServerError().body(response);
    }
}
