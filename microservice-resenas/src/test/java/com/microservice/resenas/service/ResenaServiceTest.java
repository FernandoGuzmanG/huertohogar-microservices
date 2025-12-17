package com.microservice.resenas.service;

import com.microservice.resenas.client.ProductoFeignClient;
import com.microservice.resenas.client.UsuarioFeignClient;
import com.microservice.resenas.dto.*;
import com.microservice.resenas.model.Resena;
import com.microservice.resenas.repository.ResenaRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResenaServiceTest {

    @Mock
    private ResenaRepository resenaRepository;

    @Mock
    private ProductoFeignClient productoFeignClient;

    @Mock
    private UsuarioFeignClient usuarioFeignClient;

    @InjectMocks
    private ResenaService resenaService;


    @Test
    void registrarResena_Exitoso() {
        String sku = "FR001";
        Long idUsuario = 1L;
        Integer calificacion = 5;
        String comentario = "Excelente producto";

        ProductoDTO productoMock = new ProductoDTO();
        productoMock.setId("FR001");
        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(productoMock);

        Resena resenaGuardada = new Resena();
        resenaGuardada.setId(10L);
        resenaGuardada.setSkuProducto(sku);
        resenaGuardada.setCalificacion(calificacion);
        resenaGuardada.setComentario(comentario);

        when(resenaRepository.save(any(Resena.class))).thenReturn(resenaGuardada);

        Resena resultado = resenaService.registrarResena(sku, idUsuario, calificacion, comentario);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals(sku, resultado.getSkuProducto());
        verify(productoFeignClient).obtenerProductoPorSku(sku);
        verify(resenaRepository).save(any(Resena.class));
    }

    @Test
    void registrarResena_CalificacionInvalida() {
        assertThrows(IllegalArgumentException.class, () ->
                resenaService.registrarResena("FR001", 1L, 6, "Muy mal")
        );

        verifyNoInteractions(productoFeignClient);
        verifyNoInteractions(resenaRepository);
    }

    @Test
    void registrarResena_ProductoNoExiste() {
        String sku = "NO-EXISTE";

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenThrow(FeignException.NotFound.class);

        assertThrows(RuntimeException.class, () ->
                resenaService.registrarResena(sku, 1L, 5, "Comentario")
        );

        verify(resenaRepository, never()).save(any());
    }

    @Test
    void registrarResena_ProductoNull() {
        String sku = "FR001";
        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                resenaService.registrarResena(sku, 1L, 5, "Comentario")
        );

        assertTrue(ex.getMessage().contains("no devolvió datos válidos"));
    }


    @Test
    void obtenerResenasPorProducto_ConUsuario() {
        String sku = "FR001";
        Long idUsuario = 2L;

        Resena resena = new Resena();
        resena.setId(1L);
        resena.setSkuProducto(sku);
        resena.setIdUsuario(idUsuario);
        resena.setCalificacion(4);
        resena.setComentario("Bueno");
        resena.setFechaCreacion(LocalDateTime.now());

        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setNombreCompleto("Juan Perez");

        when(resenaRepository.findBySkuProducto(sku)).thenReturn(Arrays.asList(resena));
        when(usuarioFeignClient.obtenerNombreUsuario(idUsuario)).thenReturn(usuarioDTO);

        List<ResenaResponseDTO> lista = resenaService.obtenerResenasPorProducto(sku);

        assertEquals(1, lista.size());
        assertEquals("Juan Perez", lista.get(0).getNombreUsuario());
        assertEquals("Bueno", lista.get(0).getComentario());
    }

    @Test
    void obtenerResenasPorProducto_UsuarioFalla() {
        String sku = "FR001";
        Long idUsuario = 99L;

        Resena resena = new Resena();
        resena.setIdUsuario(idUsuario);

        when(resenaRepository.findBySkuProducto(sku)).thenReturn(Arrays.asList(resena));
        when(usuarioFeignClient.obtenerNombreUsuario(idUsuario)).thenThrow(new RuntimeException("Servicio down"));

        List<ResenaResponseDTO> lista = resenaService.obtenerResenasPorProducto(sku);

        assertEquals(1, lista.size());
        assertEquals("Usuario Desconocido", lista.get(0).getNombreUsuario());
    }

    @Test
    void obtenerResenasPorProducto_ListaVacia() {
        String sku = "VACIO";
        when(resenaRepository.findBySkuProducto(sku)).thenReturn(Collections.emptyList());

        List<ResenaResponseDTO> lista = resenaService.obtenerResenasPorProducto(sku);

        assertTrue(lista.isEmpty());
    }


    @Test
    void obtenerEstadisticas_Exitoso() {
        String sku = "FR001";
        ProductoDTO prod = new ProductoDTO();
        prod.setId("FR001");

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(prod);
        when(resenaRepository.calcularPromedioPorProducto(sku)).thenReturn(4.5);
        when(resenaRepository.countBySkuProducto(sku)).thenReturn(10);

        ResenaEstadisticasDTO stats = resenaService.obtenerEstadisticasPorProducto(sku);

        assertEquals(sku, stats.getSkuProducto());
        assertEquals(4.5, stats.getPromedioCalificacion());
        assertEquals(10, stats.getTotalResenas());
    }

    @Test
    void obtenerEstadisticas_SinResenas() {
        String sku = "NUEVO";
        ProductoDTO prod = new ProductoDTO();
        prod.setId("NUEVO");

        when(productoFeignClient.obtenerProductoPorSku(sku)).thenReturn(prod);
        when(resenaRepository.calcularPromedioPorProducto(sku)).thenReturn(null);
        when(resenaRepository.countBySkuProducto(sku)).thenReturn(0);

        ResenaEstadisticasDTO stats = resenaService.obtenerEstadisticasPorProducto(sku);

        assertEquals(0.0, stats.getPromedioCalificacion());
        assertEquals(0, stats.getTotalResenas());
    }
}