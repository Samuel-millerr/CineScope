package com.project.cinescope.core.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Validation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardError> handleException(Exception e, HttpServletRequest request) {
        StandardError error = new StandardError(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error not handled by the application",
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR.value()).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        ValidationError error = new ValidationError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation error",
                e.getBindingResult().getFieldErrors().stream()
                        .collect(
                                Collectors.toMap(
                                        fieldError -> fieldError.getField(),
                                        fieldError -> fieldError.getDefaultMessage()
                                )
                        ),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(DefaultException.class)
    public ResponseEntity<StandardError> handleDefaultException(DefaultException e, HttpServletRequest request) {
        StandardError error = new StandardError(
                Instant.now(),
                e.getStatus().value(),
                e.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(e.getStatus()).body(error);
    }
}
