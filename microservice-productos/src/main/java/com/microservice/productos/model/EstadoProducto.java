package com.microservice.productos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "estado_producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo para definir el estado de un producto (e.g., DISPONIBLE, AGOTADO).")
public class EstadoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del estado.", example = "1")
    private Long idEstado;

    @Column(length = 30, nullable = false, unique = true)
    @Schema(description = "Nombre del estado.", example = "DISPONIBLE", allowableValues = {"DISPONIBLE", "AGOTADO", "INACTIVO"})
    private String nombreEstado;

    @OneToMany(mappedBy = "estado", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Producto> productos;
}
