package com.microservice.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema; // <--- Importar
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "DTO que mapea la respuesta del microservicio de Carrito (Feign Client).")
public class CarritoResponseDTO {

    @Schema(description = "Suma total del valor de todos los ítems en el carrito.", example = "25000")
    private Integer subtotalGlobal;

    @Schema(description = "Lista de productos contenidos en el carrito.")
    private List<ItemCarritoResponseDTO> items;
}