package com.microservice.pedidos.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "detalles_pedidos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Entidad que representa una línea de detalle (producto) dentro de un pedido.")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del detalle en la base de datos.", example = "1")
    private Long id;

    @Column(name = "sku_producto", nullable = false)
    @Schema(description = "Código SKU único del producto comprado.", example = "FR001")
    private String skuProducto;

    @Column(name = "nombre_producto")
    @Schema(description = "Nombre del producto al momento de la compra (snapshot).", example = "Manzanas Fuji")
    private String nombreProducto;

    @Column(name = "precio_unitario")
    @Schema(description = "Precio del producto al momento de la compra.", example = "1200")
    private Integer precioUnitario;

    @Schema(description = "Cantidad de unidades compradas.", example = "2")
    private Integer cantidad;

    @Schema(description = "Subtotal calculado (precio * cantidad).", example = "2400")
    private Integer subtotal;

    // Relación con el Padre (Pedido)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    @JsonBackReference
    @Schema(description = "Referencia al pedido padre al que pertenece este detalle.")
    private Pedido pedido;
}