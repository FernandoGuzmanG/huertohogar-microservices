package com.microservice.pedidos.controller;

import com.microservice.pedidos.model.EstadoPedido;
import com.microservice.pedidos.model.Pedido;
import com.microservice.pedidos.security.RoleValidator;
import com.microservice.pedidos.service.PedidoService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PedidoController.class)
@AutoConfigureMockMvc(addFilters = false)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @MockitoBean
    private RoleValidator roleValidator;


    @Test
    void crearPedido_Exitoso() throws Exception {
        String direccion = "Av. Siempre Viva 742";
        Long userId = 1L;

        Pedido pedidoMock = new Pedido();
        pedidoMock.setId(10L);
        pedidoMock.setUsuarioId(userId);
        pedidoMock.setDireccionEnvio(direccion);
        pedidoMock.setEstado(EstadoPedido.PENDIENTE);
        pedidoMock.setTotal(5000);
        pedidoMock.setFechaCreacion(LocalDateTime.now());

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);

        when(pedidoService.crearPedidoDesdeCarrito(userId, direccion)).thenReturn(pedidoMock);

        mockMvc.perform(post("/api/pedidos")
                        .param("direccion", direccion))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.direccionEnvio").value(direccion))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void crearPedido_ErrorServicio() throws Exception {
        String direccion = "Calle Error";
        Long userId = 1L;

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);

        when(pedidoService.crearPedidoDesdeCarrito(userId, direccion))
                .thenThrow(new RuntimeException("Error al procesar carrito"));

        mockMvc.perform(post("/api/pedidos")
                        .param("direccion", direccion))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void obtenerPedidos_Exitoso() throws Exception {
        Long userId = 1L;

        Pedido p1 = new Pedido(); p1.setId(1L); p1.setTotal(1000);
        Pedido p2 = new Pedido(); p2.setId(2L); p2.setTotal(2000);

        List<Pedido> lista = Arrays.asList(p1, p2);

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(pedidoService.obtenerPedidosPorUsuario(userId)).thenReturn(lista);

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].total").value(1000));
    }

    @Test
    void obtenerPedidos_SinContenido() throws Exception {
        Long userId = 1L;

        when(roleValidator.getUserId(any(HttpServletRequest.class))).thenReturn(userId);
        when(pedidoService.obtenerPedidosPorUsuario(userId)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isNoContent());
    }
}