package com.microservice.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Schema(description = "DTO que representa la información pública y detallada de un producto en el catálogo.")
public class ProductoDTO {

    @Schema(description = "Identificador único o SKU del producto.", example = "FR001")
    private String id;

    @Schema(description = "Nombre comercial del producto.", example = "Manzanas Fuji")
    private String nombre;

    @Schema(description = "Precio unitario de venta en pesos chilenos.", example = "1500")
    private Integer precio;

    @Schema(description = "Cantidad disponible en inventario.", example = "50")
    private Integer stock;

    @Schema(description = "Descripción detallada de las características del producto.", example = "Manzanas rojas frescas, ideales para postres y colaciones.")
    private String descripcion;

    @Schema(description = "Código o ID de la categoría a la que pertenece.", example = "FRUTAS")
    private String categoria;

    @Schema(description = "Nombre legible de la categoría (útil para mostrar en filtros del frontend).", example = "Frutas de Estación")
    private String categoriaNombre;

    @Schema(description = "Unidad de medida para la venta.", example = "kg")
    private String unidad;

    @Schema(description = "Lugar de origen o procedencia del producto.", example = "Curicó, Chile")
    private String origen;

    @Schema(description = "URL de la imagen representativa del producto.", example = "https://res.cloudinary.com/huertohogar/frutas/manzana.jpg")
    private String imagen;
}