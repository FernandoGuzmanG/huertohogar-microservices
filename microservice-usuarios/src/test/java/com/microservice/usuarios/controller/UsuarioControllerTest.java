package com.microservice.usuarios.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.usuarios.dto.*;
import com.microservice.usuarios.security.RoleValidator;
import com.microservice.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.HttpServletRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private RoleValidator roleValidator;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void login_Exitoso() throws Exception {
        LoginRequest request = new LoginRequest("test@mail.com", "123456");
        LoginResponse response = new LoginResponse("dummy-token");

        when(usuarioService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("dummy-token"));
    }

    @Test
    void login_CredencialesInvalidas() throws Exception {
        LoginRequest request = new LoginRequest("test@mail.com", "wrong");

        when(usuarioService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas."));

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas."));
    }

    @Test
    void register_Exitoso() throws Exception {
        RegisterRequest request = new RegisterRequest("Juan", "juan@mail.com", "123456");
        LoginResponse response = new LoginResponse("new-token");

        when(usuarioService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/usuarios/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("new-token"));
    }

    @Test
    void register_CorreoDuplicado() throws Exception {
        RegisterRequest request = new RegisterRequest("Juan", "juan@mail.com", "123456");

        when(usuarioService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Correo ya registrado"));

        mockMvc.perform(post("/api/usuarios/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Correo ya registrado")); // CORREGIDO: mensaje -> message
    }

    @Test
    void getProfile_Exitoso() throws Exception {
        Long userId = 1L;
        UsuarioProfileDTO profile = new UsuarioProfileDTO();
        profile.setNombreCompleto("Juan Perez");

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(usuarioService.obtenerPerfil(userId)).thenReturn(profile);

        mockMvc.perform(get("/api/usuarios/perfil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Juan Perez"));
    }

    @Test
    void getProfile_ErrorServicio() throws Exception {
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(1L);
        when(usuarioService.obtenerPerfil(1L)).thenThrow(new RuntimeException("Error inesperado"));

        mockMvc.perform(get("/api/usuarios/perfil"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error inesperado"));
    }

    @Test
    void updateProfile_Exitoso() throws Exception {
        Long userId = 1L;
        UpdateProfileRequestDTO request = new UpdateProfileRequestDTO();
        request.setNombreCompleto("Nuevo Nombre");

        UsuarioProfileDTO response = new UsuarioProfileDTO();
        response.setNombreCompleto("Nuevo Nombre");

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(usuarioService.actualizarPerfil(eq(userId), any(UpdateProfileRequestDTO.class))).thenReturn(response);

        mockMvc.perform(put("/api/usuarios/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Nuevo Nombre"));
    }

    @Test
    void cambiarClave_Exitoso() throws Exception {
        Long userId = 1L;
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setClaveActual("old");
        request.setNuevaClave("new");
        request.setConfirmacionNuevaClave("new");

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doNothing().when(usuarioService).cambiarClave(eq(userId), any(ChangePasswordRequestDTO.class));

        mockMvc.perform(patch("/api/usuarios/cambiar-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Contraseña actualizada exitosamente."));
    }

    @Test
    void cambiarClave_ErrorValidacion() throws Exception {
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(1L);
        doThrow(new RuntimeException("Claves no coinciden"))
                .when(usuarioService).cambiarClave(anyLong(), any(ChangePasswordRequestDTO.class));

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();

        mockMvc.perform(patch("/api/usuarios/cambiar-clave")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Claves no coinciden"));
    }
}