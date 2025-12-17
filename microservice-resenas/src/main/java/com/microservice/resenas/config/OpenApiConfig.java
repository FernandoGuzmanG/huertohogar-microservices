package com.microservice.resenas.config;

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
                        .title("API de Reseñas - HuertoHogar")
                        .description("Microservicio de Reseñas: crear y obtener reseñas")
                        .version("1.0.0"));
    }
}

