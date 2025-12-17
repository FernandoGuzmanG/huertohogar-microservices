package com.microservice.carrito.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> handleStockInsuficiente(StockInsuficienteException ex) {
        Map<String, Object> response = new HashMap<>();

        // Usamos claves estándar para que el frontend pueda leerlo fácil
        response.put("status", HttpStatus.CONFLICT.value());
        response.put("error", "Stock Insuficiente");

        // Este es el mensaje que verás en la alerta del frontend
        response.put("message", ex.getMessage());
        response.put("timestamp", LocalDateTime.now());

        // Detalles extra por si quieres mostrar "Quedan solo 2 unidades"
        Map<String, Object> detalles = new HashMap<>();
        detalles.put("sku", ex.getSku());
        detalles.put("stockDisponible", ex.getStockDisponible());
        detalles.put("cantidadEnCarrito", ex.getCantidadEnCarrito());
        detalles.put("cantidadSolicitada", ex.getCantidadSolicitada());

        response.put("detalles", detalles);

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}