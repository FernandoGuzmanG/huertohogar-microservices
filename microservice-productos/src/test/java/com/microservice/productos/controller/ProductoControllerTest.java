package com.microservice.productos.controller;

import com.microservice.productos.dto.ProductoDTO;
import com.microservice.productos.model.Producto;
import com.microservice.productos.security.RoleValidator;
import com.microservice.productos.service.ProductoService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private RoleValidator roleValidator;


    @Test
    void obtenerTodos_Exitoso() throws Exception {
        ProductoDTO p1 = new ProductoDTO();
        p1.setId("SKU1");
        p1.setNombre("Manzana");

        List<ProductoDTO> lista = Arrays.asList(p1);

        when(productoService.obtenerTodosLosProductos()).thenReturn(lista);

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Manzana"));
    }

    @Test
    void obtenerTodos_SinContenido() throws Exception {
        when(productoService.obtenerTodosLosProductos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isNoContent());
    }

    @Test
    void obtenerPorSku_Exitoso() throws Exception {
        ProductoDTO p = new ProductoDTO();
        p.setId("SKU1");
        p.setNombre("Pera");

        when(productoService.obtenerProductoPorSku("SKU1")).thenReturn(Optional.of(p));

        mockMvc.perform(get("/api/productos/SKU1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Pera"));
    }

    @Test
    void obtenerPorSku_NoEncontrado() throws Exception {
        when(productoService.obtenerProductoPorSku("SKU-X")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/SKU-X"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado con SKU: SKU-X"));
    }

    @Test
    void buscarDinamico_Exitoso() throws Exception {
        ProductoDTO p = new ProductoDTO();
        p.setNombre("Manzana Roja");

        when(productoService.buscarProductosDinamico("Manzana", null))
                .thenReturn(Arrays.asList(p));

        mockMvc.perform(get("/api/productos/filtrar")
                        .param("nombre", "Manzana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Manzana Roja"));
    }

    @Test
    void buscarDinamico_Vacio() throws Exception {
        when(productoService.buscarProductosDinamico(any(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/productos/filtrar"))
                .andExpect(status().isNoContent());
    }

    @Test
    void actualizarStock_Exitoso() throws Exception {
        String sku = "SKU1";
        int cantidad = 10;

        Producto actualizado = new Producto();
        actualizado.setSku(sku);
        actualizado.setStock(20);

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(1L);
        when(productoService.actualizarStock(sku, cantidad)).thenReturn(actualizado);

        mockMvc.perform(put("/api/productos/{sku}/stock", sku)
                        .param("cantidad", String.valueOf(cantidad)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void actualizarStock_NoEncontrado() throws Exception {
        String sku = "SKU-X";
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(1L);
        when(productoService.actualizarStock(sku, 5)).thenReturn(null);

        mockMvc.perform(put("/api/productos/{sku}/stock", sku)
                        .param("cantidad", "5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado con SKU: SKU-X"));
    }

    @Test
    void actualizarStock_ErrorNegocio() throws Exception {
        String sku = "SKU1";
        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(1L);
        when(productoService.actualizarStock(sku, -100))
                .thenThrow(new RuntimeException("Stock insuficiente"));

        mockMvc.perform(put("/api/productos/{sku}/stock", sku)
                        .param("cantidad", "-100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Stock insuficiente"));
    }

    @Test
    void actualizarStock_NoAutorizado() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido"))
                .when(roleValidator).getUserId(any(HttpServletRequest.class));

        mockMvc.perform(put("/api/productos/SKU1/stock")
                        .param("cantidad", "10"))
                .andExpect(status().isUnauthorized());
    }
}