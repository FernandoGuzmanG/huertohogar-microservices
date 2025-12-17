package com.microservice.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta que representa un ítem individual dentro del carrito, incluyendo datos enriquecidos del producto.")
public class ItemCarritoResponseDTO {
    @Schema(description = "Identificador único del ítem en el carrito.", example = "1")
    private Long idItemCarrito;

    @Schema(description = "SKU del producto.", example = "FR001")
    private String sku;

    @Schema(description = "Cantidad de este producto en el carrito.", example = "5")
    private Integer cantidad;

    @Schema(description = "Monto total calculado para esta cantidad de producto.", example = "6000")
    private Integer montoTotal;

    // Datos enriquecidos desde Productos
    @Schema(description = "Nombre del producto (enriquecido desde el microservicio de Productos).", example = "Manzanas Fuji")
    private String nombreProducto;

    @Schema(description = "URL de la imagen del producto.", example = "https://ejemplo.com/img/manzana.jpg" )
    private String urlImagen;

    @Schema(description = "Unidad de medida del producto.", example = "kilo")
    private String unidadMedida;

    @Schema(description = "Precio unitario actual del producto.", example = "1200")
    private Integer precioUnitarioActual;
}
