package com.microservice.productos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo principal de la entidad Producto, representando un artículo disponible para la venta.")
public class Producto {

    @Id
    @Column(length = 20, nullable = false)
    @Schema(description = "Identificador único del producto (Stock Keeping Unit).", example = "FR001")
    private String sku;

    @Column(length = 100, nullable = false)
    @Schema(description = "Nombre comercial del producto.", example = "Manzanas Fuji")
    private String nombreProducto;

    @Column(columnDefinition = "TEXT", nullable = false)
    @Schema(description = "Descripción detallada del producto.", example = "Manzanas Fuji crujientes y dulces, cultivadas en el Valle del Maule. Perfectas para...")
    private String descripcion;

    @Column(nullable = false)
    @Schema(description = "Precio unitario del producto.", example = "1200")
    private Integer precio;

    @Column(length = 50, nullable = false)
    @Schema(description = "Unidad de medida para la venta (e.g., unidad, kilo, litro).", example = "kilo")
    private String unidadMedida;

    @Column(nullable = false)
    @Schema(description = "Cantidad de unidades disponibles en inventario.", example = "150")
    private Integer stock;

    @Column(length = 100, nullable = false)
    @Schema(description = "Lugar o fuente de origen del producto.", example = "Valle del Maule")
    private String origen;

    @Column(nullable = false)
    @Schema(description = "URL de la imagen principal del producto.", example = "https://ejemplo.com/imagen/manzana.jpg" )
    private String urlImagen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria")
    @JsonIgnoreProperties("productos")
    @Schema(description = "Categoría a la que pertenece el producto.", implementation = CategoriaProducto.class)
    private CategoriaProducto categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado")
    @JsonIgnoreProperties("productos")
    @Schema(description = "Estado actual del producto (e.g., DISPONIBLE, AGOTADO).", implementation = EstadoProducto.class)
    private EstadoProducto estado;
}
