package com.microservice.pedidos.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Entidad cabecera que representa una transacción de compra completa.")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del pedido.", example = "105")
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    @Schema(description = "ID del usuario que realizó el pedido.", example = "2")
    private Long usuarioId;

    @Column(name = "fecha_creacion")
    @Schema(description = "Fecha y hora exacta en que se confirmó el pedido.")
    private LocalDateTime fechaCreacion;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Estado actual del ciclo de vida del pedido.", example = "PENDIENTE")
    private EstadoPedido estado;

    @Schema(description = "Monto total a pagar por el pedido completo.", example = "15000")
    private Integer total;

    @Column(name = "direccion_envio")
    @Schema(description = "Dirección física donde se despacharán los productos.", example = "Av. Siempre Viva 742, Santiago")
    private String direccionEnvio;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    @Builder.Default
    @Schema(description = "Lista de productos incluidos en este pedido.")
    private List<DetallePedido> items = new ArrayList<>();

    public void addDetalle(DetallePedido detalle) {
        items.add(detalle);
        detalle.setPedido(this);
    }

    @PrePersist
    public void prePersist() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = EstadoPedido.PENDIENTE;
        }
    }
}