package com.microservice.pedidos.client;

import com.microservice.pedidos.dto.CarritoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "microservice-gateway", configuration = FeignClientConfig.class)
public interface CartFeignClient {

    @GetMapping("/api/carrito")
    CarritoResponseDTO obtenerCarritoUsuario();

    @DeleteMapping("/api/carrito")
    void limpiarCarrito();
}