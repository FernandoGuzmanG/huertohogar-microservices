package com.microservice.productos.controller;

import com.microservice.productos.dto.ErrorResponseDTO;
import com.microservice.productos.dto.ProductoDTO;
import com.microservice.productos.model.Producto;
import com.microservice.productos.service.ProductoService;
import com.microservice.productos.security.RoleValidator; // Asumiendo que esta es tu clase validadora
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Gestión de Productos", description = "Endpoints para la consulta y gestión de inventario de productos.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private RoleValidator roleValidator;

    @Operation(
            summary = "Obtener todos los productos",
            description = "Recupera una lista de todos los productos disponibles. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos obtenida exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ProductoDTO.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "No hay productos registrados."
            )
    })
    @GetMapping
    public ResponseEntity<List<ProductoDTO>> obtenerTodosLosProductos() {
        List<ProductoDTO> productos = productoService.obtenerTodosLosProductos();
        if (productos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(productos);
    }

    @Operation(
            summary = "Obtener producto por SKU",
            description = "Recupera los detalles de un producto específico usando su SKU. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto encontrado exitosamente.",
                    content = @Content(schema = @Schema(implementation = ProductoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            )
    })
    @GetMapping("/{sku}")
    public ResponseEntity<?> obtenerProductoPorSku(
            @Parameter(description = "SKU del producto a buscar.", example = "FR001")
            @PathVariable String sku) {

        Optional<ProductoDTO> productoOptional = productoService.obtenerProductoPorSku(sku);

        if (productoOptional.isPresent()) {
            return ResponseEntity.ok(productoOptional.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponseDTO(
                            HttpStatus.NOT_FOUND.value(),
                            "Producto no encontrado con SKU: " + sku,
                            "NotFoundException"
                    ));
        }
    }

    @Operation(
            summary = "Buscar productos dinámicamente",
            description = "Busca productos por nombre o por ID de categoría. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos filtrada obtenida exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ProductoDTO.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "No se encontraron productos con los criterios de búsqueda."
            )
    })
    @GetMapping("/filtrar")
    public ResponseEntity<List<ProductoDTO>> buscarProductosDinamico(
            @Parameter(description = "Nombre parcial del producto.", example = "Manzana") @RequestParam(required = false) String nombre,
            @Parameter(description = "ID de la categoría.", example = "5") @RequestParam(required = false) Long idCategoria) {

        List<ProductoDTO> productos = productoService.buscarProductosDinamico(nombre, idCategoria);

        if (productos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(productos);
    }


    @Operation(
            summary = "Actualizar stock de un producto",
            description = "Actualiza la cantidad de stock de un producto. Requiere autenticación (token JWT válido)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Stock actualizado exitosamente.",
                    content = @Content(schema = @Schema(implementation = Producto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error en la solicitud (ej. cantidad inválida o error de negocio).",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            )
    })
    @PutMapping("/{sku}/stock")
    public ResponseEntity<?> actualizarStock(
            @Parameter(description = "SKU del producto a actualizar.", example = "HH-MAN-001") @PathVariable String sku,
            @Parameter(description = "Cantidad a sumar o restar del stock.", example = "10") @RequestParam int cantidad,
            @Parameter(hidden = true) HttpServletRequest request) {

        try {
            roleValidator.getUserId(request);

            Producto productoActualizado = productoService.actualizarStock(sku, cantidad);

            if (productoActualizado != null) {
                return ResponseEntity.ok(productoActualizado);
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponseDTO(
                            HttpStatus.NOT_FOUND.value(),
                            "Producto no encontrado con SKU: " + sku,
                            "NotFoundException"
                    ));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponseDTO(
                            HttpStatus.UNAUTHORIZED.value(),
                            "Acceso denegado: " + e.getReason(),
                            e.getClass().getSimpleName()
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponseDTO(
                            HttpStatus.BAD_REQUEST.value(),
                            e.getMessage(),
                            e.getClass().getSimpleName()
                    ));
        }
    }
}