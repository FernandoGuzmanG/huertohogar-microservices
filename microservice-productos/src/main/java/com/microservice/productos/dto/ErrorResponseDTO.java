package com.microservice.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "Estructura estándar para la respuesta de errores de la API.")
public class ErrorResponseDTO {

    @Schema(description = "Código de estado HTTP de la respuesta.", example = "400")
    private final int status;

    @Schema(description = "Mensaje descriptivo del error para el usuario.", example = "Correo ya registrado")
    private final String message;

    @Schema(description = "Tipo de excepción ocurrida (opcional).", example = "IllegalArgumentException")
    private final String error; // Nombre de la excepción

    public ErrorResponseDTO(int status, String message, String error) {
        this.status = status;
        this.message = message;
        this.error = error;
    }

    public ErrorResponseDTO(int status, String message) {
        this.status = status;
        this.message = message;
        this.error = null;
    }
}