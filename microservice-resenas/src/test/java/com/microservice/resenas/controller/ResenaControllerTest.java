package com.microservice.resenas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.resenas.dto.ResenaEstadisticasDTO;
import com.microservice.resenas.dto.ResenaResponseDTO;
import com.microservice.resenas.model.Resena;
import com.microservice.resenas.security.RoleValidator;
import com.microservice.resenas.service.ResenaService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ResenaController.class)
@AutoConfigureMockMvc(addFilters = false)
class ResenaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResenaService resenaService;

    @MockitoBean
    private RoleValidator roleValidator;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void registrarResena_Exitoso() throws Exception {
        ResenaController.ResenaBodyRequestDTO requestDTO = new ResenaController.ResenaBodyRequestDTO();
        requestDTO.skuProducto = "HH-MAN-001";
        requestDTO.calificacion = 5;
        requestDTO.comentario = "Excelente";

        Resena resenaMock = new Resena();
        resenaMock.setId(1L);
        resenaMock.setSkuProducto("HH-MAN-001");
        resenaMock.setCalificacion(5);

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(10L);
        when(resenaService.registrarResena(anyString(), anyLong(), anyInt(), anyString()))
                .thenReturn(resenaMock);

        mockMvc.perform(post("/api/resenas/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.skuProducto").value("HH-MAN-001"));
    }


    @Test
    void obtenerResenasPorProducto_Exitoso() throws Exception {
        String sku = "HH-MAN-001";
        ResenaResponseDTO dto1 = new ResenaResponseDTO();
        dto1.setId(1L);
        dto1.setComentario("Bueno");

        ResenaResponseDTO dto2 = new ResenaResponseDTO();
        dto2.setId(2L);
        dto2.setComentario("Malo");

        List<ResenaResponseDTO> lista = Arrays.asList(dto1, dto2);

        when(resenaService.obtenerResenasPorProducto(sku)).thenReturn(lista);

        // Act & Assert
        mockMvc.perform(get("/api/resenas/{sku}", sku))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].comentario").value("Bueno"));
    }

    @Test
    void obtenerResenasPorProducto_NoEncontrado() throws Exception {
        String sku = "NO-EXISTE";
        when(resenaService.obtenerResenasPorProducto(sku))
                .thenThrow(new RuntimeException("Producto no encontrado"));

        mockMvc.perform(get("/api/resenas/{sku}", sku))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado"));
    }


    @Test
    void obtenerEstadisticas_Exitoso() throws Exception {
        String sku = "HH-MAN-001";
        ResenaEstadisticasDTO stats = new ResenaEstadisticasDTO();
        stats.setSkuProducto(sku);
        stats.setPromedioCalificacion(4.5);
        stats.setTotalResenas(10);

        when(resenaService.obtenerEstadisticasPorProducto(sku)).thenReturn(stats);

        mockMvc.perform(get("/api/resenas/{sku}/estadisticas", sku))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedioCalificacion").value(4.5))
                .andExpect(jsonPath("$.totalResenas").value(10));
    }

    @Test
    void obtenerEstadisticas_ErrorServicio() throws Exception {
        String sku = "ERROR";
        when(resenaService.obtenerEstadisticasPorProducto(sku))
                .thenThrow(new RuntimeException("Error al conectar microservicio"));

        mockMvc.perform(get("/api/resenas/{sku}/estadisticas", sku))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Error al conectar microservicio"));
    }
}