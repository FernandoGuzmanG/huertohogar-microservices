package com.microservice.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "DTO de respuesta para el login y registro exitoso, conteniendo el token de autenticación.")
public class LoginResponse {

    @Schema(description = "Token JWT (JSON Web Token) para la autenticación de futuras peticiones.",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..")
    private final String token;

    public LoginResponse(String token) {
        this.token = token;
    }
}
