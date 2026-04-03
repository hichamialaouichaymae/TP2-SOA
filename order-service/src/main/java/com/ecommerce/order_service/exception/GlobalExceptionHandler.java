package com.ecommerce.order_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Gère nos erreurs personnalisées (Stock, Produit introuvable)
    @ExceptionHandler(OrderProcessingException.class)
    public ResponseEntity<String> handleOrderException(OrderProcessingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    // Gère les erreurs générales (ex: Service Produit éteint / Time-out)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Le service distant est indisponible ou une erreur technique est survenue.");
    }
}