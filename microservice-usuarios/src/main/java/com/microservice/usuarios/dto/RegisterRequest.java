package com.microservice.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos necesarios para registrar un nuevo usuario")
public record RegisterRequest(
        @Schema(description = "Nombre completo del usuario", example = "Fernando Guzmán")
        String nombreCompleto,

        @Schema(description = "Correo electrónico del usuario", example = "cliente@correo.com")
        String correo,

        @Schema(description = "Contraseña para la cuenta del usuario", example = "claveSegura123")
        String clave
) {}
