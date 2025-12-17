package com.microservice.pedidos.dto;

import io.swagger.v3.oas.annotations.media.Schema; // <--- Importar
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para la creación manual de pedidos (Estructura de solicitud).")
public class PedidoDTO {

    @Schema(description = "Dirección física de envío.", example = "Av. Siempre Viva 742")
    private String direccionEnvio;

    @Schema(description = "Monto total calculado del pedido.", example = "15000")
    private Integer total;

    @Schema(description = "Lista de detalles/productos del pedido.")
    private List<DetallePedidoDTO> items;
}