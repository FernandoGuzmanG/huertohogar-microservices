package com.microservice.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "DTO de respuesta que representa el estado completo del carrito de compras de un usuario.")
public class CarritoResponseDTO {
    @Schema(description = "Identificador único del usuario propietario del carrito.", example = "1")
    private Long idUsuario;

    @Schema(description = "Suma total del valor de todos los ítems en el carrito.", example = "25000")
    private Integer subtotalGlobal;

    @Schema(description = "Lista de ítems actualmente en el carrito.")
    private List<ItemCarritoResponseDTO> items;
}
