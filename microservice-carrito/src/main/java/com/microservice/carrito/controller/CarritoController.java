package com.microservice.carrito.controller;

import com.microservice.carrito.dto.CarritoResponseDTO;
import com.microservice.carrito.service.CarritoService;
import com.microservice.carrito.security.RoleValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito" )
@Tag(name = "Gestión de Carrito", description = "Endpoints para la manipulación del carrito de compras del usuario autenticado.")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private RoleValidator roleValidator;

    @Operation(
            summary = "Obtener el carrito de compras",
            description = "Recupera el carrito de compras del usuario autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Carrito recuperado exitosamente.",
                    content = @Content(schema = @Schema(implementation = CarritoResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido."
            )
    })
    @GetMapping
    public ResponseEntity<CarritoResponseDTO> obtenerCarrito(
            @Parameter(hidden = true) HttpServletRequest request) {

        Long idUsuario = roleValidator.getUserId(request);
        return ResponseEntity.ok(carritoService.obtenerCarritoCompleto(idUsuario));
    }

    @Operation(
            summary = "Agregar un ítem al carrito",
            description = "Agrega un producto al carrito. Verifica stock antes de agregar."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ítem agregado correctamente.",
                    content = @Content(schema = @Schema(implementation = String.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Stock insuficiente.",
                    content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"status\": 409, \"message\": \"Stock insuficiente...\"}"))
            ),
            @ApiResponse(responseCode = "401", description = "No autorizado")
    })
    @PostMapping
    public ResponseEntity<String> agregarItem(
            @Parameter(hidden = true) HttpServletRequest request,
            @RequestParam String sku,
            @RequestParam Integer cantidad) {

        Long idUsuario = roleValidator.getUserId(request);
        carritoService.agregarItem(idUsuario, sku, cantidad);

        return ResponseEntity.ok("Item agregado correctamente");
    }

    @Operation(summary = "Modificar la cantidad de un ítem")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cantidad actualizada."),
            @ApiResponse(
                    responseCode = "409",
                    description = "Stock insuficiente para la nueva cantidad.",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(responseCode = "404", description = "Ítem no encontrado.")
    })
    @PutMapping("/{sku}")
    public ResponseEntity<String> modificarCantidad(
            @Parameter(hidden = true) HttpServletRequest request,
            @PathVariable String sku,
            @RequestParam Integer cantidad) {

        Long idUsuario = roleValidator.getUserId(request);
        carritoService.modificarCantidad(idUsuario, sku, cantidad);
        return ResponseEntity.ok("Cantidad actualizada");
    }

    @Operation(
            summary = "Eliminar un ítem del carrito",
            description = "Elimina un producto específico del carrito del usuario autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ítem eliminado.",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Item eliminado"))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido."
            )
    })
    @DeleteMapping("/{sku}")
    public ResponseEntity<String> eliminarItem(
            @Parameter(hidden = true) HttpServletRequest request,
            @Parameter(description = "SKU del producto a eliminar.", example = "HH-MAN-001") @PathVariable String sku) {

        Long idUsuario = roleValidator.getUserId(request);
        carritoService.eliminarItem(idUsuario, sku);
        return ResponseEntity.ok("Item eliminado");
    }

    @Operation(
            summary = "Vaciar el carrito de compras",
            description = "Elimina todos los ítems del carrito del usuario autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Carrito vaciado.",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Carrito vaciado"))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido."
            )
    })
    @DeleteMapping
    public ResponseEntity<String> vaciarCarrito(
            @Parameter(hidden = true) HttpServletRequest request) {

        Long idUsuario = roleValidator.getUserId(request);
        carritoService.vaciarCarrito(idUsuario);
        return ResponseEntity.ok("Carrito vaciado");
    }


    @Operation(
            summary = "Obtener contador de ítems del carrito",
            description = "Devuelve la cantidad total de productos que el usuario tiene actualmente en su carrito."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Contador recuperado exitosamente.",
                    content = @Content(schema = @Schema(implementation = Integer.class, example = "3"))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido."
            )
    })
    @GetMapping("/contador")
    public ResponseEntity<Integer> getContadorCarrito(
            @Parameter(hidden = true) HttpServletRequest request) {
        
        Long idUsuario = roleValidator.getUserId(request);
        Integer contador = carritoService.obtenerContadorCarrito(idUsuario);
        return ResponseEntity.ok(contador);
    }
}
