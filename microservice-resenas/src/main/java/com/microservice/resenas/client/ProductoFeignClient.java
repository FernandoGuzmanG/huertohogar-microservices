package com.microservice.resenas.client;

import com.microservice.resenas.dto.ProductoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// El nombre del microservicio debe coincidir con el 'spring.application.name' del microservicio de Productos
@FeignClient(name = "microservice-productos")
public interface ProductoFeignClient {

    // Asume que el Microservicio de Productos tiene un endpoint para obtener el producto por SKU
    @GetMapping("/api/productos/{sku}")
    ProductoDTO obtenerProductoPorSku(@PathVariable("sku") String sku);
}
