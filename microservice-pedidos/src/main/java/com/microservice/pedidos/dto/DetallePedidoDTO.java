package com.microservice.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para el detalle de un ítem en la creación manual de pedidos.")
public class DetallePedidoDTO {

    @Schema(description = "SKU del producto.", example = "FR001")
    private String sku;

    @Schema(description = "Nombre del producto.", example = "Manzanas Fuji")
    private String nombre;

    @Schema(description = "Precio al momento de la compra.", example = "1200")
    private Integer precio;

    @Schema(description = "Cantidad comprada.", example = "2")
    private Integer cantidad;
}