package com.microservice.carrito.service;

import com.microservice.carrito.client.ProductoFeignClient;
import com.microservice.carrito.dto.CarritoResponseDTO;
import com.microservice.carrito.dto.ProductoDTO;
import com.microservice.carrito.exception.StockInsuficienteException;
import com.microservice.carrito.model.Carrito;
import com.microservice.carrito.model.ItemCarrito;
import com.microservice.carrito.repository.CarritoRepository;
import com.microservice.carrito.repository.ItemCarritoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarritoServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private ItemCarritoRepository itemCarritoRepository;

    @Mock
    private ProductoFeignClient productoFeignClient;

    @InjectMocks
    private CarritoService carritoService;

    private ProductoDTO crearProductoDto(String sku, int stock, int precio) {
        ProductoDTO p = new ProductoDTO();
        p.setSku(sku);
        p.setNombre("Producto Test");
        p.setStock(stock);
        p.setPrecio(precio);
        p.setUnidadMedida("UN");
        p.setUrlImagen("img.jpg");
        return p;
    }

    private Carrito crearCarritoDummy(Long idUsuario) {
        Carrito c = new Carrito();
        c.setIdUsuario(idUsuario);
        c.setSubtotalGlobal(0);
        c.setItems(new ArrayList<>());
        return c;
    }


    @Test
    void agregarItem_NuevoItem_Exitoso() {
        Long userId = 1L;
        String sku = "PROD-1";
        Integer cantidad = 2;
        ProductoDTO productoInfo = crearProductoDto(sku, 10, 1000);

        Carrito carrito = crearCarritoDummy(userId);

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(productoInfo);
        when(carritoRepository.findById(userId)).thenReturn(Optional.of(carrito));

        carritoService.agregarItem(userId, sku, cantidad);

        verify(carritoRepository).save(carrito);
        assertEquals(1, carrito.getItems().size());
        assertEquals(2, carrito.getItems().getFirst().getCantidad());
        assertEquals(2000, carrito.getItems().getFirst().getMontoTotal());
    }

    @Test
    void agregarItem_ItemExistente_SumaCantidad() {
        Long userId = 1L;
        String sku = "PROD-1";
        ProductoDTO productoInfo = crearProductoDto(sku, 20, 1000);

        Carrito carrito = crearCarritoDummy(userId);
        ItemCarrito itemExistente = new ItemCarrito();
        itemExistente.setSku(sku);
        itemExistente.setCantidad(3);
        itemExistente.setMontoTotal(3000);
        carrito.getItems().add(itemExistente);

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(productoInfo);
        when(carritoRepository.findById(userId)).thenReturn(Optional.of(carrito));

        carritoService.agregarItem(userId, sku, 2);

        assertEquals(1, carrito.getItems().size());
        assertEquals(5, carrito.getItems().get(0).getCantidad());
        assertEquals(5000, carrito.getItems().get(0).getMontoTotal());
    }

    @Test
    void agregarItem_StockInsuficiente_LanzaExcepcion() {
        String sku = "PROD-1";
        ProductoDTO productoInfo = crearProductoDto(sku, 5, 1000);
        Carrito carrito = crearCarritoDummy(1L);

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(productoInfo);
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        assertThrows(StockInsuficienteException.class, () ->
                carritoService.agregarItem(1L, sku, 10)
        );

        verify(carritoRepository, never()).save(any());
    }

    @Test
    void agregarItem_CantidadInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
                carritoService.agregarItem(1L, "SKU", -1)
        );
    }


    @Test
    void modificarCantidad_Exitoso() {
        String sku = "PROD-1";
        ProductoDTO prod = crearProductoDto(sku, 50, 100);
        Carrito carrito = crearCarritoDummy(1L);

        ItemCarrito item = new ItemCarrito();
        item.setSku(sku);
        item.setCantidad(1);
        carrito.getItems().add(item);

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(prod);
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        carritoService.modificarCantidad(1L, sku, 5);

        assertEquals(5, item.getCantidad());
        assertEquals(500, item.getMontoTotal());
        verify(carritoRepository).save(carrito);
    }

    @Test
    void modificarCantidad_CeroEliminaItem() {
        String sku = "PROD-1";
        Carrito carrito = crearCarritoDummy(1L);
        ItemCarrito item = new ItemCarrito();
        item.setSku(sku);
        carrito.getItems().add(item);

        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        carritoService.modificarCantidad(1L, sku, 0);

        assertTrue(carrito.getItems().isEmpty());
        verify(carritoRepository).save(carrito);
    }


    @Test
    void eliminarItem_Exitoso() {
        Carrito carrito = crearCarritoDummy(1L);
        ItemCarrito item = new ItemCarrito();
        item.setSku("SKU-DEL");
        carrito.getItems().add(item);

        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        carritoService.eliminarItem(1L, "SKU-DEL");

        assertTrue(carrito.getItems().isEmpty());
    }

    @Test
    void eliminarItem_NoEncontrado() {
        Carrito carrito = crearCarritoDummy(1L);
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        assertThrows(RuntimeException.class, () ->
                carritoService.eliminarItem(1L, "SKU-NO-EXISTE")
        );
    }

    @Test
    void vaciarCarrito_Exitoso() {
        Carrito carrito = crearCarritoDummy(1L);
        carrito.getItems().add(new ItemCarrito());
        carrito.getItems().add(new ItemCarrito());

        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        carritoService.vaciarCarrito(1L);

        assertTrue(carrito.getItems().isEmpty());
        verify(carritoRepository).save(carrito);
    }

    @Test
    void obtenerCarritoCompleto_MapeoCorrecto() {
        String sku = "PROD-A";
        Carrito carrito = crearCarritoDummy(1L);
        ItemCarrito item = new ItemCarrito();
        item.setIdItemCarrito(100L);
        item.setSku(sku);
        item.setCantidad(2);
        item.setMontoTotal(200);
        carrito.getItems().add(item);
        carrito.setSubtotalGlobal(200);

        ProductoDTO prodInfo = crearProductoDto(sku, 10, 100);
        prodInfo.setNombre("Nombre Real");

        when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));
        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(prodInfo);

        CarritoResponseDTO dto = carritoService.obtenerCarritoCompleto(1L);

        assertEquals(1L, dto.getIdUsuario());
        assertEquals(200, dto.getSubtotalGlobal());
        assertEquals(1, dto.getItems().size());

        assertEquals("Nombre Real", dto.getItems().getFirst().getNombreProducto());
    }


    @Test
    void obtenerContadorCarrito_SumaCantidades() {
        ItemCarrito i1 = new ItemCarrito(); i1.setCantidad(2);
        ItemCarrito i2 = new ItemCarrito(); i2.setCantidad(3);

        when(itemCarritoRepository.findByCarrito_IdUsuario(1L))
                .thenReturn(Arrays.asList(i1, i2));

        Integer contador = carritoService.obtenerContadorCarrito(1L);

        assertEquals(5, contador);
    }


    @Test
    void obtenerProductoExterno_FalloFeign() {
        when(productoFeignClient.obtenerProductoPorSku(anyString()))
                .thenThrow(new RuntimeException("Connection Refused"));

        Carrito carrito = crearCarritoDummy(1L);
        lenient().when(carritoRepository.findById(1L)).thenReturn(Optional.of(carrito));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                carritoService.agregarItem(1L, "SKU", 1)
        );

        assertTrue(ex.getMessage().contains("Error al conectar con Microservicio Productos"));
    }
}