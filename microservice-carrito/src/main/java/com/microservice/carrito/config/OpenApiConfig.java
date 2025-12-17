package com.microservice.carrito.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Carrito - HuertoHogar")
                        .description("Microservicio de carrito: agregar y quitar productos al carrito")
                        .version("1.0.0"));
    }
}

