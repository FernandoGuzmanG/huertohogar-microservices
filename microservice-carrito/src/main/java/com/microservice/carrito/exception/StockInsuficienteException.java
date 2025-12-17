package com.microservice.carrito.exception;

import lombok.Getter;

@Getter
public class StockInsuficienteException extends RuntimeException {

    private final String sku;
    private final Integer stockDisponible;
    private final Integer cantidadEnCarrito;
    private final Integer cantidadSolicitada;

    public StockInsuficienteException(String sku, Integer stockDisponible, Integer cantidadEnCarrito, Integer cantidadSolicitada) {
        super(String.format("Stock insuficiente para SKU %s. Disponible: %d, En Carrito: %d, Intentas sumar: %d",
                sku, stockDisponible, cantidadEnCarrito, cantidadSolicitada));
        this.sku = sku;
        this.stockDisponible = stockDisponible;
        this.cantidadEnCarrito = cantidadEnCarrito;
        this.cantidadSolicitada = cantidadSolicitada;
    }
}