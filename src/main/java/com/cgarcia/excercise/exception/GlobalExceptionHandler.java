package com.cgarcia.excercise.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Validation errors (e.g., invalid email or password)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = "Error de validación";

        if (!ex.getBindingResult().getAllErrors().isEmpty()) {
            FieldError fieldError = (FieldError) ex.getBindingResult().getAllErrors().get(0);
            message = fieldError.getDefaultMessage();
        }

        Map<String, String> body = new HashMap<>();
        body.put("mensaje", message);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // Duplicate email or business logic
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(RuntimeException ex) {
        String message = ex.getMessage().contains("correo") ?
                "El correo ya registrado" : ex.getMessage();

        Map<String, String> body = new HashMap<>();
        body.put("mensaje", message);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // Fallback for unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneric(Exception ex) {
        Map<String, String> body = new HashMap<>();
        body.put("mensaje", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
