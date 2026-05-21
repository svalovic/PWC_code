package com.pwc.routing.controller;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Single @RestControllerAdvice for all exception handling (CLAUDE.md).
 *
 * <p>Keeps exception logic out of controllers and gives a single place
 * to extend if new error cases arise (e.g. rate limiting, auth errors).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Triggered when a path variable fails {@code @Pattern} validation.
     * Returns 400 — same contract as "no route found", since the input is invalid.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Void> handleValidationError(ConstraintViolationException ignored) {
        return ResponseEntity.badRequest().build();
    }
}
