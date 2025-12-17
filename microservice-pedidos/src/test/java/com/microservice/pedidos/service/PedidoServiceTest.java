package com.microservice.pedidos.service;

import com.microservice.pedidos.client.CartFeignClient;
import com.microservice.pedidos.dto.CarritoResponseDTO;
import com.microservice.pedidos.dto.ItemCarritoResponseDTO;
import com.microservice.pedidos.model.EstadoPedido;
import com.microservice.pedidos.model.Pedido;
import com.microservice.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private CartFeignClient cartFeignClient;

    @InjectMocks
    private PedidoService pedidoService;

    // --- TEST CREAR PEDIDO ---

    @Test
    void crearPedido_Exitoso() {
        // Arrange
        Long usuarioId = 1L;
        String direccion = "Av. Siempre Viva 742";

        // 1. Preparamos el carrito simulado que devolverá Feign
        ItemCarritoResponseDTO item = new ItemCarritoResponseDTO();
        item.setSku("FR001");
        item.setNombreProducto("Manzana");
        item.setPrecioUnitarioActual(1000);
        item.setCantidad(2);
        item.setMontoTotal(2000);

        CarritoResponseDTO carritoMock = new CarritoResponseDTO();
        carritoMock.setSubtotalGlobal(2000);
        carritoMock.setItems(Collections.singletonList(item));

        // 2. Simulamos comportamiento de los mocks
        when(cartFeignClient.obtenerCarritoUsuario()).thenReturn(carritoMock);
        // Simulamos que al guardar, devuelve el mismo objeto (para poder asertarlo)
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Pedido resultado = pedidoService.crearPedidoDesdeCarrito(usuarioId, direccion);

        // Assert
        assertNotNull(resultado);
        assertEquals(usuarioId, resultado.getUsuarioId());
        assertEquals(direccion, resultado.getDireccionEnvio());
        assertEquals(2000, resultado.getTotal());
        assertEquals(EstadoPedido.PENDIENTE, resultado.getEstado());
        assertEquals(1, resultado.getItems().size());

        // Verificamos el detalle del ítem transformado
        assertEquals("FR001", resultado.getItems().get(0).getSkuProducto());
        assertEquals(2000, resultado.getItems().get(0).getSubtotal());

        // Verificamos que se llamó a limpiar carrito
        verify(cartFeignClient).limpiarCarrito();
    }

    @Test
    void crearPedido_CarritoVacio() {
        // Arrange
        CarritoResponseDTO carritoVacio = new CarritoResponseDTO();
        carritoVacio.setItems(new ArrayList<>());

        when(cartFeignClient.obtenerCarritoUsuario()).thenReturn(carritoVacio);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                pedidoService.crearPedidoDesdeCarrito(1L, "Direccion")
        );

        assertEquals("El carrito está vacío o no se pudo recuperar.", ex.getMessage());

        // Verificar que NUNCA se guardó nada en la BD
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearPedido_CarritoNull() {
        // Arrange: Feign devuelve null (microservicio caído o error)
        when(cartFeignClient.obtenerCarritoUsuario()).thenReturn(null);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                pedidoService.crearPedidoDesdeCarrito(1L, "Direccion")
        );

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearPedido_FalloAlLimpiarCarrito() {
        // Este test es importante: Tu código tiene un try-catch al limpiar el carrito.
        // Si limpiar falla, el pedido DEBE crearse igual (no debe lanzar excepción).

        // Arrange
        ItemCarritoResponseDTO item = new ItemCarritoResponseDTO(); // Setup mínimo
        item.setSku("A"); item.setCantidad(1); item.setMontoTotal(100);
        CarritoResponseDTO carritoMock = new CarritoResponseDTO();
        carritoMock.setItems(Collections.singletonList(item));
        carritoMock.setSubtotalGlobal(100);

        when(cartFeignClient.obtenerCarritoUsuario()).thenReturn(carritoMock);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        // Simulamos que limpiar carrito lanza excepción
        doThrow(new RuntimeException("Error de conexión con carrito")).when(cartFeignClient).limpiarCarrito();

        // Act
        Pedido resultado = pedidoService.crearPedidoDesdeCarrito(1L, "Dir");

        // Assert
        assertNotNull(resultado); // El pedido se creó aunque falló el limpiar
        verify(pedidoRepository).save(any(Pedido.class)); // Se guardó en BD
    }

    // --- TEST OBTENER PEDIDOS POR USUARIO ---

    @Test
    void obtenerPedidosPorUsuario_Exitoso() {
        // Arrange
        Long userId = 1L;
        Pedido p1 = new Pedido(); p1.setId(10L);
        Pedido p2 = new Pedido(); p2.setId(11L);

        when(pedidoRepository.findByUsuarioId(userId)).thenReturn(Arrays.asList(p1, p2));

        // Act
        List<Pedido> lista = pedidoService.obtenerPedidosPorUsuario(userId);

        // Assert
        assertEquals(2, lista.size());
        verify(pedidoRepository).findByUsuarioId(userId);
    }
}