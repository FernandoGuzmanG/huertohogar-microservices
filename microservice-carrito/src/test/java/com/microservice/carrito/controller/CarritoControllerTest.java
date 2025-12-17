package com.microservice.carrito.controller;

import com.microservice.carrito.dto.CarritoResponseDTO;
import com.microservice.carrito.dto.ItemCarritoResponseDTO;
import com.microservice.carrito.exception.StockInsuficienteException;
import com.microservice.carrito.security.RoleValidator;
import com.microservice.carrito.service.CarritoService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarritoController.class)
@AutoConfigureMockMvc(addFilters = false)
class CarritoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarritoService carritoService;

    @MockitoBean
    private RoleValidator roleValidator;



    @Test
    void obtenerCarrito_Exitoso() throws Exception {
        Long userId = 1L;
        CarritoResponseDTO carritoDTO = new CarritoResponseDTO();
        carritoDTO.setIdUsuario(userId);
        carritoDTO.setSubtotalGlobal(1000);
        
        ItemCarritoResponseDTO item = new ItemCarritoResponseDTO(1L, "SKU1", 1, 1000, "Prod", "url", "un", 1000);
        carritoDTO.setItems(Collections.singletonList(item));

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(carritoService.obtenerCarritoCompleto(userId)).thenReturn(carritoDTO);

        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotalGlobal").value(1000))
                .andExpect(jsonPath("$.items[0].sku").value("SKU1"));
    }


    @Test
    void agregarItem_Exitoso() throws Exception {
        Long userId = 1L;
        String sku = "SKU-A";
        Integer cantidad = 2;

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doNothing().when(carritoService).agregarItem(userId, sku, cantidad);

        mockMvc.perform(post("/api/carrito")
                        .param("sku", sku)
                        .param("cantidad", String.valueOf(cantidad)))
                .andExpect(status().isOk())
                .andExpect(content().string("Item agregado correctamente"));
    }

    @Test
    void agregarItem_StockInsuficiente() throws Exception {
        
        Long userId = 1L;
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doThrow(new StockInsuficienteException("SKU1", 10, 5, 20))
                .when(carritoService).agregarItem(anyLong(), anyString(), anyInt());

        
        try {
            mockMvc.perform(post("/api/carrito")
                            .param("sku", "SKU1")
                            .param("cantidad", "20"));
        } catch (Exception e) {
            assert(e.getCause() instanceof StockInsuficienteException);
        }
    }


    @Test
    void modificarCantidad_Exitoso() throws Exception {
        Long userId = 1L;
        String sku = "SKU-B";
        Integer nuevaCantidad = 5;

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doNothing().when(carritoService).modificarCantidad(userId, sku, nuevaCantidad);

        mockMvc.perform(put("/api/carrito/{sku}", sku)
                        .param("cantidad", String.valueOf(nuevaCantidad)))
                .andExpect(status().isOk())
                .andExpect(content().string("Cantidad actualizada"));
    }


    @Test
    void eliminarItem_Exitoso() throws Exception {
        Long userId = 1L;
        String sku = "SKU-DEL";

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doNothing().when(carritoService).eliminarItem(userId, sku);

        mockMvc.perform(delete("/api/carrito/{sku}", sku))
                .andExpect(status().isOk())
                .andExpect(content().string("Item eliminado"));
    }


    @Test
    void vaciarCarrito_Exitoso() throws Exception {
        Long userId = 1L;

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        doNothing().when(carritoService).vaciarCarrito(userId);

        mockMvc.perform(delete("/api/carrito"))
                .andExpect(status().isOk())
                .andExpect(content().string("Carrito vaciado"));
    }


    @Test
    void getContador_Exitoso() throws Exception {
        Long userId = 1L;
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(carritoService.obtenerContadorCarrito(userId)).thenReturn(5);

        mockMvc.perform(get("/api/carrito/contador"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }
}