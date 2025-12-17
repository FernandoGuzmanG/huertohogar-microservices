package com.microservice.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO de solicitud para actualizar la información de perfil (no incluye la clave).")
public class UpdateProfileRequestDTO {

    @Schema(description = "Nuevo nombre completo.", example = "Andrea López M.")
    private String nombreCompleto;

    @Schema(description = "Nueva biografía.", example = "Apasionada por el home office y las plantas.")
    private String biografia;

    @Schema(description = "Nueva dirección principal de entrega.", example = "Calle Falsa 1234, Depto 101")
    private String direccionEntrega;
}