package com.microservice.usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO de solicitud para cambiar la contraseña de un usuario.")
public class ChangePasswordRequestDTO {

    @Schema(description = "Contraseña actual del usuario.", example = "password123")
    private String claveActual;

    @Schema(description = "Nueva contraseña deseada.", example = "NuevaClave2025")
    private String nuevaClave;

    @Schema(description = "Confirmación de la nueva contraseña.", example = "NuevaClave2025")
    private String confirmacionNuevaClave;
}