package com.microservice.usuarios.controller;

import com.microservice.usuarios.dto.*;
import com.microservice.usuarios.security.RoleValidator;
import com.microservice.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Gestión de Usuarios", description = "Endpoints para el registro, autenticación, y administración del perfil de usuario.")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RoleValidator roleValidator;

    @Operation(
            summary = "Autenticar usuario",
            description = "Este endpoint permite a un usuario autenticarse mediante su correo y contraseña. "
                    + "Si las credenciales son válidas, se devuelve un token JWT."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autenticación exitosa. Token JWT devuelto.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = LoginResponse.class,
                                    example = "{\"token\": \"eyJhbGciOiJIUzI1NiJ9...\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Credenciales inválidas o usuario no encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = String.class,
                                    example = "Error: Credenciales inválidas"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Usuario inactivo",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = String.class,
                                    example = "Error: Usuario inactivo"
                            )
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = usuarioService.login(request);
            return ResponseEntity.ok(response);
        } catch (UsernameNotFoundException e) {
            ErrorResponseDTO errorDto = new ErrorResponseDTO(HttpStatus.UNAUTHORIZED.value(), e.getMessage(), "UsernameNotFoundException");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto);
        } catch (BadCredentialsException e) {
            ErrorResponseDTO errorDto = new ErrorResponseDTO(HttpStatus.UNAUTHORIZED.value(), "Credenciales inválidas.", "BadCredentialsException");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto);
        } catch (DisabledException e) {
            ErrorResponseDTO errorDto = new ErrorResponseDTO(HttpStatus.FORBIDDEN.value(), "Usuario inactivo.", "DisabledException");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorDto);
        }
    }



    @Operation(
            summary = "Registrar un nuevo usuario y obtener token de acceso.",
            description = "Este endpoint permite a un nuevo usuario registrarse en la plataforma. "
                    + "El rol asignado por defecto será CLIENTE y el estado será ACTIVO. Devuelve el token JWT.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Objeto con los datos necesarios para crear un nuevo usuario",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RegisterRequest.class))
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario registrado exitosamente. Devuelve el token de acceso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = LoginResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error en la solicitud (correo ya registrado u otro dato inválido)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = String.class,
                                    example = "Error: Correo ya registrado"
                            )
                    )
            )
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            LoginResponse response = usuarioService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (BadCredentialsException e) {
            ErrorResponseDTO errorDto = new ErrorResponseDTO(HttpStatus.UNAUTHORIZED.value(), "Error de credenciales.", "BadCredentialsException");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto);
        } catch (IllegalArgumentException e) {
            ErrorResponseDTO errorDto = new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), e.getMessage(), "IllegalArgumentException");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
        }
    }


    @Operation(
            summary = "Obtener perfil de usuario autenticado.",
            description = "Recupera la información pública del perfil del usuario autenticado (nombre, biografía, dirección) usando el token."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil recuperado exitosamente.",
                    content = @Content(schema = @Schema(implementation = UsuarioProfileDTO.class))),
            @ApiResponse(responseCode = "400", description = "Error al obtener perfil",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/perfil")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        try {
            roleValidator.requireRole(request, "CLIENTE");
            Long idUsuario = roleValidator.getUserId(request);
            UsuarioProfileDTO profile = usuarioService.obtenerPerfil(idUsuario);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            // AHORA DEVUELVE JSON
            ErrorResponseDTO error = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    e.getClass().getSimpleName()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(
            summary = "Actualizar perfil de usuario autenticado.",
            description = "Actualiza los campos modificables del perfil."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil actualizado exitosamente.",
                    content = @Content(schema = @Schema(implementation = UsuarioProfileDTO.class))),
            @ApiResponse(responseCode = "400", description = "Error al actualizar",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/perfil")
    public ResponseEntity<?> updateProfile(
            HttpServletRequest request,
            @RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de perfil a actualizar.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UpdateProfileRequestDTO.class))
            ) UpdateProfileRequestDTO requestDTO) {
        try {
            Long idUsuario = roleValidator.getUserId(request);
            UsuarioProfileDTO profile = usuarioService.actualizarPerfil(idUsuario, requestDTO);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            ErrorResponseDTO error = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(), // Ej: "Biografía muy larga"
                    e.getClass().getSimpleName()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(
            summary = "Cambiar la contraseña del usuario autenticado.",
            description = "Permite al usuario autenticado cambiar su contraseña."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contraseña actualizada exitosamente."),
            @ApiResponse(responseCode = "400", description = "Error (ej. Clave actual incorrecta)",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PatchMapping("/cambiar-clave")
    public ResponseEntity<?> cambiarClave(
            HttpServletRequest request,
            @RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Clave actual y nuevas claves.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ChangePasswordRequestDTO.class))
            ) ChangePasswordRequestDTO requestDTO) {
        try {
            Long idUsuario = roleValidator.getUserId(request);
            usuarioService.cambiarClave(idUsuario, requestDTO);
            return ResponseEntity.ok(java.util.Collections.singletonMap("message", "Contraseña actualizada exitosamente."));
        } catch (RuntimeException e) {
            ErrorResponseDTO error = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    e.getClass().getSimpleName()
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Obtener nombre de usuario para uso interno (Feign)")
    @GetMapping("/nombre/{id}")
    public ResponseEntity<UsuarioDTO> obtenerNombreUsuario(@PathVariable Long id) {
        UsuarioDTO nombreUsuario = usuarioService.buscarNombreUsuario(id);

        return ResponseEntity.ok(nombreUsuario);
    }
}