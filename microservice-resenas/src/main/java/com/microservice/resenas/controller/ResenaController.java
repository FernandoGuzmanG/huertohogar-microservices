package com.microservice.resenas.controller;

import com.microservice.resenas.dto.ErrorResponseDTO;
import com.microservice.resenas.dto.ResenaEstadisticasDTO;
import com.microservice.resenas.dto.ResenaResponseDTO;
import com.microservice.resenas.model.Resena;
import com.microservice.resenas.service.ResenaService;
import com.microservice.resenas.security.RoleValidator;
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

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@Tag(name = "Gestión de Reseñas", description = "Endpoints para registrar, consultar y obtener estadísticas de reseñas de productos.")
public class ResenaController {

    @Autowired
    private ResenaService resenaService;

    @Autowired
    private RoleValidator roleValidator;

    @Schema(description = "DTO para registrar una nueva reseña.")
    public static class ResenaBodyRequestDTO {
        @Schema(description = "SKU del producto a reseñar.", example = "HH-MAN-001")
        public String skuProducto;
        @Schema(description = "Calificación del producto (1-5).", example = "5")
        public Integer calificacion;
        @Schema(description = "Comentario del usuario.", example = "Excelente producto.")
        public String comentario;
    }

    @Operation(
            summary = "Registrar una nueva reseña",
            description = "Permite al usuario autenticado registrar una reseña para un producto. El ID del usuario se obtiene del token."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Reseña registrada exitosamente.",
                    content = @Content(schema = @Schema(implementation = Resena.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Acceso denegado: Token JWT faltante o inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación o negocio (ej. calificación fuera de rango).",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            )
    })
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarResena(
            @Parameter(hidden = true) HttpServletRequest request,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la reseña.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ResenaBodyRequestDTO.class))
            ) @RequestBody ResenaBodyRequestDTO requestBody) {

        try {
            // Validamos autenticación obteniendo el ID
            Long idUsuario = roleValidator.getUserId(request);

            Resena nuevaResena = resenaService.registrarResena(
                    requestBody.skuProducto,
                    idUsuario,
                    requestBody.calificacion,
                    requestBody.comentario
            );

            return new ResponseEntity<>(nuevaResena, HttpStatus.CREATED);

        } catch (RuntimeException e) {
            // Capturamos validaciones de negocio (ej: ya reseñó este producto, calificación inválida)
            ErrorResponseDTO error = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    e.getClass().getSimpleName()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(
            summary = "Obtener reseñas por producto",
            description = "Obtiene todas las reseñas registradas para un SKU de producto. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de reseñas obtenida exitosamente.",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ResenaResponseDTO.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado o error al buscar.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            )
    })
    @GetMapping("/{sku}")
    public ResponseEntity<?> obtenerResenasPorProducto(
            @Parameter(description = "SKU del producto.", example = "HH-MAN-001") @PathVariable String sku) {

        try {
            List<ResenaResponseDTO> resenas = resenaService.obtenerResenasPorProducto(sku);
            return ResponseEntity.ok(resenas);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponseDTO(HttpStatus.NOT_FOUND.value(), e.getMessage(), "DataNotFound"));
        }
    }

    @Operation(
            summary = "Obtener estadísticas de reseñas",
            description = "Calcula y devuelve la calificación promedio y el conteo de reseñas para un SKU. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estadísticas obtenidas exitosamente.",
                    content = @Content(schema = @Schema(implementation = ResenaEstadisticasDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Error al obtener estadísticas.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))
            )
    })
    @GetMapping("/{sku}/estadisticas")
    public ResponseEntity<?> obtenerEstadisticasPorProducto(
            @Parameter(description = "SKU del producto.", example = "HH-MAN-001") @PathVariable String sku) {

        try {
            ResenaEstadisticasDTO estadisticas = resenaService.obtenerEstadisticasPorProducto(sku);
            return ResponseEntity.ok(estadisticas);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponseDTO(HttpStatus.NOT_FOUND.value(), e.getMessage(), "DataNotFound"));
        }
    }

    @ExceptionHandler({RuntimeException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(RuntimeException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                ex.getClass().getSimpleName()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}