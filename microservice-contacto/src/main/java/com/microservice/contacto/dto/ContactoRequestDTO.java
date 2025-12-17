package com.microservice.contacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO de solicitud para enviar un mensaje de contacto.")
public class ContactoRequestDTO {
    @Schema(description = "Nombre de la persona.", example = "Ana María López")
    private String nombre;
    @Schema(description = "Correo electrónico de contacto.", example = "ana.lopez@mail.com")
    private String email;
    @Schema(description = "Asunto del mensaje", example = "Consulta sobre manzanas.")
    private String asunto;
    @Schema(description = "Contenido del mensaje.", example = "Las manzanas se venden al por mayor?")
    private String mensaje;
}