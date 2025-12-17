package com.microservice.resenas.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Modelo principal de la entidad Reseña, representando la opinión y calificación de un usuario sobre un producto.")
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único de la reseña.", example = "101")
    private Long id;

    @Schema(description = "SKU del producto al que se refiere la reseña.", example = "HH-MAN-001")
    private String skuProducto;

    @Schema(description = "ID del usuario que creó la reseña.", example = "15")
    private Long idUsuario;

    @Schema(description = "Calificación del producto (de 1 a 5).", example = "5", minimum = "1", maximum = "5")
    private Integer calificacion;

    @Column(length = 300)
    @Schema(description = "Comentario u opinión del usuario sobre el producto.", example = "Excelente calidad, muy frescas y sabrosas.")
    private String comentario;

    @Schema(description = "Fecha y hora de creación de la reseña.", example = "2025-11-26T10:30:00")
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }
}

