package com.microservice.usuarios.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "DTO utilizado internamente para transferir nombre del Usuario.")
public class UsuarioDTO {
    @Schema(description = "Nombre completo del usuario.", example = "Andrea López M.")
    private String nombreCompleto;
}
