package com.microservice.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO de respuesta que representa la información pública del perfil del usuario.")
public class UsuarioProfileDTO {

    @Schema(description = "Nombre completo del usuario.", example = "Andrea López M.")
    private String nombreCompleto;

    @Schema(description = "Biografía del usuario.", example = "Apasionada por el home office y las plantas.")
    private String biografia;

    @Schema(description = "Dirección principal de entrega.", example = "Calle Falsa 1234, Depto 101")
    private String direccionEntrega;
}