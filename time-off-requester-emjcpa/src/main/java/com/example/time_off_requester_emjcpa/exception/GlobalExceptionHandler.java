package com.example.time_off_requester_emjcpa.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// This class handles exceptions globally for your application
@RestControllerAdvice
public class GlobalExceptionHandler {

    // It Handles all those validation errors when @Valid fails)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationException(MethodArgumentNotValidException ex) {
        // Collect all field errors and join them into a single message
        String errorMsg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation error");
        // Return a 400 Bad Request with the error message
        return ResponseEntity.badRequest().body(errorMsg);
    }

    // It Handles illegal argument errors like when it throws a IllegalArgumentException)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        // Return a 400 Bad Request with the exception message
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}