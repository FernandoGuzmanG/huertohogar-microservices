package com.microservice.pedidos.model;

public enum EstadoPedido {
    PENDIENTE,      // Recién creado
    CONFIRMADO,     // Pago exitoso (si hubiera pasarela real)
    EN_PREPARACION, // Bodega armando el pedido
    ENVIADO,        // En camino
    ENTREGADO,      // Recibido por cliente
    CANCELADO       // Anulado
}