package com.microservice.resenas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta que contiene las estadísticas de calificación de un producto.")
public class ResenaEstadisticasDTO {
    @Schema(description = "SKU del producto al que se refieren las estadísticas.", example = "HH-MAN-001")
    private String skuProducto;

    @Schema(description = "Calificación promedio calculada de todas las reseñas.", example = "4.5")
    private Double promedioCalificacion;

    @Schema(description = "Número total de reseñas registradas para el producto.", example = "120")
    private Integer totalResenas;
}
