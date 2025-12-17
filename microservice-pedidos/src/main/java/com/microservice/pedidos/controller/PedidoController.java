package com.microservice.pedidos.controller;

import com.microservice.pedidos.model.Pedido;
import com.microservice.pedidos.security.RoleValidator;
import com.microservice.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Controlador para la gestión del ciclo de vida de los pedidos (Checkout e Historial).")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private RoleValidator roleValidator;

    @Operation(summary = "Crear un nuevo pedido (Checkout)",
            description = "Convierte el carrito actual del usuario autenticado en un pedido formal, vacía el carrito y registra la dirección de envío.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor o carrito vacío", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Pedido> crearPedido(
            @Parameter(description = "Dirección física donde se enviarán los productos.", required = true, example = "Calle Falsa 123, Santiago")
            @RequestParam String direccion,
            HttpServletRequest request
    ) {
        try {
            Long idUsuario = roleValidator.getUserId(request);
            // La magia ocurre en el servicio conectando con el carrito
            Pedido nuevoPedido = pedidoService.crearPedidoDesdeCarrito(idUsuario, direccion);
            return new ResponseEntity<>(nuevoPedido, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Obtener historial de pedidos",
            description = "Recupera la lista de todos los pedidos realizados por el usuario autenticado (extraído del Token JWT).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de pedidos recuperada exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "204", description = "El usuario no tiene pedidos registrados", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<Pedido>> obtenerPedidosPorUsuario(HttpServletRequest request) {
        Long idUsuario = roleValidator.getUserId(request);
        List<Pedido> pedidos = pedidoService.obtenerPedidosPorUsuario(idUsuario);
        if (pedidos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(pedidos);
    }
}