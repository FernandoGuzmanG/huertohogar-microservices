package com.microservice.contacto.controller;

import com.microservice.contacto.dto.ContactoRequestDTO;
import com.microservice.contacto.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacto" )
@Tag(name = "Gestión de Contacto", description = "Endpoints para el envío de mensajes a través del formulario de contacto.")
public class ContactoController {

    @Autowired
    private ContactoService contactoService;

    @Operation(
            summary = "Enviar un mensaje de contacto",
            description = "Registra un mensaje enviado por un usuario. Endpoint público."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Mensaje de contacto registrado correctamente.",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Mensaje de contacto registrado correctamente."))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error en la solicitud (ej. datos faltantes o inválidos).",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Error: Datos inválidos."))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor."
            )
    })
    @PostMapping("/enviar")
    public ResponseEntity<String> enviarMensaje(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Datos del mensaje de contacto.",
            required = true,
            content = @Content(schema = @Schema(implementation = ContactoRequestDTO.class))
    ) @RequestBody ContactoRequestDTO requestDTO) {
        try {
            contactoService.registrarContacto(requestDTO);
            return new ResponseEntity<>("Mensaje de contacto registrado correctamente.", HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("Error interno al registrar el mensaje: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
