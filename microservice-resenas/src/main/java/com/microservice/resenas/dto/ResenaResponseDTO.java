package com.microservice.resenas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "DTO de respuesta que representa los detalles de una reseña ya creada.")
public class ResenaResponseDTO {

    @Schema(description = "Identificador único de la reseña en la base de datos.", example = "15")
    private Long id;

    @Schema(description = "SKU del producto al que pertenece la reseña.", example = "FR001")
    private String skuProducto;

    @Schema(description = "ID del usuario que escribió la reseña.", example = "3")
    private Long idUsuario;

    @Schema(description = "Nombre del usuario (útil para mostrarlo directamente en el frontend sin consultas adicionales).", example = "María González")
    private String nombreUsuario;

    @Schema(description = "Puntuación otorgada al producto (escala de 1 a 5).", example = "5")
    private Integer calificacion;

    @Schema(description = "Texto detallado de la opinión del usuario.", example = "Las manzanas llegaron muy frescas y crujientes.")
    private String comentario;

    @Schema(description = "Fecha y hora exacta de la publicación de la reseña.")
    private LocalDateTime fechaCreacion;
}