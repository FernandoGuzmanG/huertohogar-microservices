package com.microservice.productos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "categoria_producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo para clasificar los productos en categorías.")
public class CategoriaProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único de la categoría.", example = "5")
    private Long idCategoria;

    @Column(length = 50, nullable = false, unique = true)
    @Schema(description = "categoría", example = "frutas")
    private String categoria;

    @Column(length = 50, nullable = false, unique = true)
    @Schema(description = "Nombre de la categoría.", example = "Frutas Frescas")
    private String nombreCategoria;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Producto> productos;
}