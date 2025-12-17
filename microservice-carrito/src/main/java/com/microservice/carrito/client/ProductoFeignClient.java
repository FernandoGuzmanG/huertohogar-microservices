package com.microservice.carrito.client;

import com.microservice.carrito.dto.ProductoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "microservice-productos")
public interface ProductoFeignClient {

    @GetMapping("/api/productos/{sku}")
    ProductoDTO obtenerProductoPorSku(@PathVariable("sku") String sku);
}