package com.microservice.resenas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO utilizado internamente para transferir datos básicos de un producto desde el microservicio de Productos.")
public class ProductoDTO {
    @Schema(description = "SKU del producto.", example = "FR001")
    private String id;
}
