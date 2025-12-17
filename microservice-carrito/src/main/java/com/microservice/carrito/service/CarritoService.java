package com.microservice.carrito.service;

import com.microservice.carrito.client.ProductoFeignClient;
import com.microservice.carrito.dto.CarritoResponseDTO;
import com.microservice.carrito.dto.ItemCarritoResponseDTO;
import com.microservice.carrito.dto.ProductoDTO;
import com.microservice.carrito.exception.StockInsuficienteException;
import com.microservice.carrito.model.Carrito;
import com.microservice.carrito.model.ItemCarrito;
import com.microservice.carrito.repository.CarritoRepository;
import com.microservice.carrito.repository.ItemCarritoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ItemCarritoRepository itemCarritoRepository;

    @Autowired
    private ProductoFeignClient productoFeignClient;

    @Transactional
    public void agregarItem(Long idUsuario, String sku, Integer cantidadASumar) {
        if (cantidadASumar <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor a 0.");
        }

        ProductoDTO producto = obtenerProductoExterno(sku);
        Carrito carrito = obtenerOCrearCarrito(idUsuario);

        Optional<ItemCarrito> itemExistenteOpt = carrito.getItems().stream()
                .filter(i -> i.getSku().equals(sku))
                .findFirst();

        int cantidadActual = itemExistenteOpt.map(ItemCarrito::getCantidad).orElse(0);
        int cantidadTotalProyectada = cantidadActual + cantidadASumar;

        if (cantidadTotalProyectada > producto.getStock()) {
            throw new StockInsuficienteException(
                    sku,
                    producto.getStock(),
                    cantidadActual,
                    cantidadASumar
            );
        }

        if (itemExistenteOpt.isPresent()) {
            ItemCarrito item = itemExistenteOpt.get();
            item.setCantidad(cantidadTotalProyectada);
            item.setMontoTotal(cantidadTotalProyectada * producto.getPrecio());
        } else {
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setSku(sku);
            nuevoItem.setCantidad(cantidadASumar);
            nuevoItem.setMontoTotal(cantidadASumar * producto.getPrecio());
            carrito.agregarItem(nuevoItem);
        }

        carritoRepository.save(carrito);
    }

    @Transactional
    public void modificarCantidad(Long idUsuario, String sku, Integer nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(idUsuario, sku);
            return;
        }

        ProductoDTO producto = obtenerProductoExterno(sku);

        if (nuevaCantidad > producto.getStock()) {
            throw new StockInsuficienteException(
                    sku,
                    producto.getStock(),
                    0,
                    nuevaCantidad
            );
        }

        Carrito carrito = obtenerOCrearCarrito(idUsuario);

        ItemCarrito item = carrito.getItems().stream()
                .filter(i -> i.getSku().equals(sku))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("El producto no está en el carrito"));

        item.setCantidad(nuevaCantidad);
        item.setMontoTotal(nuevaCantidad * producto.getPrecio());

        carrito.recalcularSubtotalGlobal();
        carritoRepository.save(carrito);
    }

    @Transactional
    public void eliminarItem(Long idUsuario, String sku) {
        Carrito carrito = obtenerOCrearCarrito(idUsuario);

        ItemCarrito item = carrito.getItems().stream()
                .filter(i -> i.getSku().equals(sku))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item no encontrado en el carrito"));

        carrito.removerItem(item);
        carritoRepository.save(carrito);
    }

    @Transactional
    public void vaciarCarrito(Long idUsuario) {
        Carrito carrito = obtenerOCrearCarrito(idUsuario);
        carrito.vaciarItems();
        carritoRepository.save(carrito);
    }

    @Transactional(readOnly = true)
    public CarritoResponseDTO obtenerCarritoCompleto(Long idUsuario) {
        Carrito carrito = obtenerOCrearCarrito(idUsuario);

        CarritoResponseDTO respuesta = new CarritoResponseDTO();
        respuesta.setIdUsuario(carrito.getIdUsuario());
        respuesta.setSubtotalGlobal(carrito.getSubtotalGlobal());

        List<ItemCarritoResponseDTO> itemsDTO = carrito.getItems().stream().map(item -> {
            ProductoDTO prodInfo = obtenerProductoExterno(item.getSku());

            return new ItemCarritoResponseDTO(
                    item.getIdItemCarrito(),
                    item.getSku(),
                    item.getCantidad(),
                    item.getMontoTotal(),
                    prodInfo.getNombre(),
                    prodInfo.getUrlImagen(),
                    prodInfo.getUnidadMedida(),
                    prodInfo.getPrecio()
            );
        }).collect(Collectors.toList());

        respuesta.setItems(itemsDTO);
        return respuesta;
    }

    public Integer obtenerContadorCarrito(Long idUsuario) {
        List<ItemCarrito> listaItems = itemCarritoRepository.findByCarrito_IdUsuario(idUsuario);
        Integer contador = 0;
        for (ItemCarrito item : listaItems) {
            if (item.getCantidad() > 0) {
                contador += item.getCantidad();
            }
        }

        return contador;
    }


    private Carrito obtenerOCrearCarrito(Long idUsuario) {
        return carritoRepository.findById(idUsuario).orElseGet(() -> {
            Carrito c = new Carrito();
            c.setIdUsuario(idUsuario);
            c.setSubtotalGlobal(0);
            return carritoRepository.save(c);
        });
    }

    private ProductoDTO obtenerProductoExterno(String sku) {
        try {
            ProductoDTO dto = productoFeignClient.obtenerProductoPorSku(sku);
            if (dto == null) throw new RuntimeException("Producto no encontrado en MS Productos");
            return dto;
        } catch (Exception e) {
            throw new RuntimeException("Error al conectar con Microservicio Productos o SKU inválido: " + sku);
        }
    }
}