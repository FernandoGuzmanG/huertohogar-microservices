package com.microservice.pedidos.client; // <--- El mismo paquete que el Cliente

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                // Recuperamos el token que llegó a Pedidos
                String token = attributes.getRequest().getHeader("Authorization");
                if (token != null) {
                    // Se lo pegamos a la petición que sale hacia Carrito
                    requestTemplate.header("Authorization", token);
                    System.out.println("DEBUG: Token propagado a Carrito: " + token.substring(0, 15) + "...");
                } else {
                    System.out.println("DEBUG: No se encontró token en la petición original.");
                }
            }
        };
    }
}