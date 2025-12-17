package com.microservice.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO utilizado internamente para transferir datos esenciales de un producto desde el microservicio de Productos.")
public class ProductoDTO {
    @Schema(description = "SKU del producto.", example = "FR001")
    private String sku;

    @Schema(description = "Nombre del producto.", example = "Manzanas Fuji")
    private String nombre;

    @Schema(description = "Precio unitario actual.", example = "1200")
    private Integer precio;

    @Schema(description = "Stock disponible.", example = "150")
    private Integer stock;

    @Schema(description = "URL de la imagen del producto.", example = "https://ejemplo.com/img/manzana.jpg" )
    private String urlImagen;

    @Schema(description = "Unidad de medida del producto.", example = "kilo")
    private String unidadMedida;
}
