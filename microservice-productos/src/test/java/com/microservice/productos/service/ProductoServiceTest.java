package com.microservice.productos.service;

import com.microservice.productos.dto.ProductoDTO;
import com.microservice.productos.model.CategoriaProducto;
import com.microservice.productos.model.Producto;
import com.microservice.productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto crearProductoDummy(String sku, String nombre, Long idCategoria) {
        CategoriaProducto cat = new CategoriaProducto();
        cat.setIdCategoria(idCategoria);
        cat.setCategoria("FRUTAS");
        cat.setNombreCategoria("Frutas Frescas");

        Producto p = new Producto();
        p.setSku(sku);
        p.setNombreProducto(nombre);
        p.setPrecio(1000);
        p.setStock(10);
        p.setDescripcion("Desc");
        p.setUnidadMedida("kg");
        p.setOrigen("Chile");
        p.setUrlImagen("img.jpg");
        p.setCategoria(cat);

        return p;
    }


    @Test
    void obtenerTodosLosProductos_Exitoso() {
        Producto p1 = crearProductoDummy("SKU1", "Manzana", 1L);
        Producto p2 = crearProductoDummy("SKU2", "Pera", 1L);

        when(productoRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<ProductoDTO> resultado = productoService.obtenerTodosLosProductos();

        assertEquals(2, resultado.size());
        assertEquals("Manzana", resultado.get(0).getNombre());
        assertEquals("Frutas Frescas", resultado.get(0).getCategoriaNombre());
    }

    // --- TEST OBTENER POR SKU ---

    @Test
    void obtenerProductoPorSku_Encontrado() {
        Producto p = crearProductoDummy("SKU1", "Manzana", 1L);
        when(productoRepository.findById("SKU1")).thenReturn(Optional.of(p));

        Optional<ProductoDTO> resultado = productoService.obtenerProductoPorSku("SKU1");

        assertTrue(resultado.isPresent());
        assertEquals("Manzana", resultado.get().getNombre());
    }

    @Test
    void obtenerProductoPorSku_NoEncontrado() {
        when(productoRepository.findById("SKU-X")).thenReturn(Optional.empty());

        Optional<ProductoDTO> resultado = productoService.obtenerProductoPorSku("SKU-X");

        assertTrue(resultado.isEmpty());
    }


    @Test
    void buscarProductosDinamico_SoloNombre() {
        Producto p = crearProductoDummy("SKU1", "Manzana Roja", 1L);
        when(productoRepository.findByNombreProductoContainingIgnoreCase("Manzana"))
                .thenReturn(Collections.singletonList(p));

        List<ProductoDTO> res = productoService.buscarProductosDinamico("Manzana", null);

        assertFalse(res.isEmpty());
        assertEquals("Manzana Roja", res.get(0).getNombre());
        verify(productoRepository).findByNombreProductoContainingIgnoreCase("Manzana");
    }

    @Test
    void buscarProductosDinamico_SoloCategoria() {
        Producto p = crearProductoDummy("SKU1", "Pera", 1L);
        when(productoRepository.findByCategoria_IdCategoria(1L))
                .thenReturn(Collections.singletonList(p));

        List<ProductoDTO> res = productoService.buscarProductosDinamico(null, 1L);

        assertFalse(res.isEmpty());
        verify(productoRepository).findByCategoria_IdCategoria(1L);
    }

    @Test
    void buscarProductosDinamico_Ambos() {
        Producto p = crearProductoDummy("SKU1", "Manzana", 1L);
        when(productoRepository.findByNombreProductoContainingIgnoreCaseAndCategoria_IdCategoria("Manzana", 1L))
                .thenReturn(Collections.singletonList(p));

        List<ProductoDTO> res = productoService.buscarProductosDinamico("Manzana", 1L);

        assertFalse(res.isEmpty());
        verify(productoRepository).findByNombreProductoContainingIgnoreCaseAndCategoria_IdCategoria("Manzana", 1L);
    }

    @Test
    void buscarProductosDinamico_Ninguno() {
        Producto p = crearProductoDummy("SKU1", "Manzana", 1L);
        when(productoRepository.findAll()).thenReturn(Collections.singletonList(p));

        List<ProductoDTO> res = productoService.buscarProductosDinamico(null, null);

        assertFalse(res.isEmpty());
        verify(productoRepository).findAll();
    }


    @Test
    void actualizarProducto_Exitoso() {
        Producto existente = crearProductoDummy("SKU1", "Viejo", 1L);
        Producto nuevosDetalles = crearProductoDummy("SKU1", "Nuevo", 2L);
        nuevosDetalles.setPrecio(5000);

        when(productoRepository.findById("SKU1")).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto actualizado = productoService.actualizarProducto("SKU1", nuevosDetalles);

        assertNotNull(actualizado);
        assertEquals("Nuevo", actualizado.getNombreProducto());
        assertEquals(5000, actualizado.getPrecio());
    }

    @Test
    void actualizarProducto_NoExiste() {
        Producto nuevosDetalles = new Producto();
        when(productoRepository.findById("SKU-X")).thenReturn(Optional.empty());

        Producto resultado = productoService.actualizarProducto("SKU-X", nuevosDetalles);

        assertNull(resultado);
        verify(productoRepository, never()).save(any());
    }


    @Test
    void actualizarStock_Aumentar() {
        Producto p = crearProductoDummy("SKU1", "Prod", 1L);
        p.setStock(10);

        when(productoRepository.findById("SKU1")).thenReturn(Optional.of(p));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto res = productoService.actualizarStock("SKU1", 5);

        assertEquals(15, res.getStock());
    }

    @Test
    void actualizarStock_DisminuirValido() {
        Producto p = crearProductoDummy("SKU1", "Prod", 1L);
        p.setStock(10);

        when(productoRepository.findById("SKU1")).thenReturn(Optional.of(p));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto res = productoService.actualizarStock("SKU1", -4);

        assertEquals(6, res.getStock());
    }

    @Test
    void actualizarStock_Insuficiente() {
        Producto p = crearProductoDummy("SKU1", "Prod", 1L);
        p.setStock(5);

        when(productoRepository.findById("SKU1")).thenReturn(Optional.of(p));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                productoService.actualizarStock("SKU1", -10)
        );

        assertEquals("Stock insuficiente para el producto: SKU1", ex.getMessage());
        verify(productoRepository, never()).save(any());
    }


    @Test
    void eliminarProducto_Exitoso() {
        when(productoRepository.existsById("SKU1")).thenReturn(true);

        boolean resultado = productoService.eliminarProducto("SKU1");

        assertTrue(resultado);
        verify(productoRepository).deleteById("SKU1");
    }

    @Test
    void eliminarProducto_NoExiste() {
        when(productoRepository.existsById("SKU-X")).thenReturn(false);

        boolean resultado = productoService.eliminarProducto("SKU-X");

        assertFalse(resultado);
        verify(productoRepository, never()).deleteById(anyString());
    }
}