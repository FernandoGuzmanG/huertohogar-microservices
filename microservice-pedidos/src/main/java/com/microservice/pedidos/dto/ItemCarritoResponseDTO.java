package com.microservice.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema; // <--- Importar
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "DTO que representa un ítem individual dentro de la respuesta del Carrito.")
public class ItemCarritoResponseDTO {

    @Schema(description = "SKU único del producto.", example = "FR001")
    private String sku;

    @Schema(description = "Nombre del producto.", example = "Manzanas Fuji")
    private String nombreProducto;

    @Schema(description = "Precio unitario actual del producto.", example = "1200")
    private Integer precioUnitarioActual;

    @Schema(description = "Cantidad seleccionada.", example = "5")
    private Integer cantidad;

    @Schema(description = "Subtotal (precio * cantidad).", example = "6000")
    private Integer montoTotal;
}