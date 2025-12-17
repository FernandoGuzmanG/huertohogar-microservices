package com.microservice.productos.service;

import com.microservice.productos.dto.ProductoDTO;
import com.microservice.productos.model.Producto;
import com.microservice.productos.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public List<ProductoDTO> obtenerTodosLosProductos() {
        List<Producto> productos = productoRepository.findAll();
        List<ProductoDTO> productosDTO = new ArrayList<>();
        for (Producto producto : productos) {
            ProductoDTO productoDTO = new ProductoDTO();
            productoDTO.setId(producto.getSku());
            productoDTO.setNombre(producto.getNombreProducto());
            productoDTO.setPrecio(producto.getPrecio());
            productoDTO.setStock(producto.getStock());
            productoDTO.setDescripcion(producto.getDescripcion());
            productoDTO.setCategoria(producto.getCategoria().getCategoria());
            productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
            productoDTO.setUnidad(producto.getUnidadMedida());
            productoDTO.setOrigen(producto.getOrigen());
            productoDTO.setImagen(producto.getUrlImagen());

            productosDTO.add(productoDTO);
        }

        return productosDTO;
    }

    public Optional<ProductoDTO> obtenerProductoPorSku(String sku) {

        Optional<Producto> productoOptional = productoRepository.findById(sku);

        if (productoOptional.isEmpty()) {
            return Optional.empty();
        }

        Producto producto = productoOptional.get();

        ProductoDTO productoDTO = new ProductoDTO();
        productoDTO.setId(producto.getSku());
        productoDTO.setNombre(producto.getNombreProducto());
        productoDTO.setPrecio(producto.getPrecio());
        productoDTO.setStock(producto.getStock());
        productoDTO.setDescripcion(producto.getDescripcion());
        productoDTO.setCategoria(producto.getCategoria().getCategoria());
        productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
        productoDTO.setUnidad(producto.getUnidadMedida());
        productoDTO.setOrigen(producto.getOrigen());
        productoDTO.setImagen(producto.getUrlImagen());

        return Optional.of(productoDTO);
    }

    public List<ProductoDTO> buscarProductosDinamico(String nombre, Long idCategoria) {
        if (nombre != null && idCategoria == null) {
            List<Producto> productos = productoRepository.findByNombreProductoContainingIgnoreCase(nombre);
            List<ProductoDTO> productosDTO = new ArrayList<>();
            for (Producto producto : productos) {
                ProductoDTO productoDTO = new ProductoDTO();
                productoDTO.setId(producto.getSku());
                productoDTO.setNombre(producto.getNombreProducto());
                productoDTO.setPrecio(producto.getPrecio());
                productoDTO.setStock(producto.getStock());
                productoDTO.setDescripcion(producto.getDescripcion());
                productoDTO.setCategoria(producto.getCategoria().getCategoria());
                productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
                productoDTO.setUnidad(producto.getUnidadMedida());
                productoDTO.setOrigen(producto.getOrigen());
                productoDTO.setImagen(producto.getUrlImagen());

                productosDTO.add(productoDTO);
            }
            return productosDTO;
        }

        else if (nombre == null && idCategoria != null) {
            List<Producto> productos = productoRepository.findByCategoria_IdCategoria(idCategoria);
            List<ProductoDTO> productosDTO = new ArrayList<>();
            for (Producto producto : productos) {
                ProductoDTO productoDTO = new ProductoDTO();
                productoDTO.setId(producto.getSku());
                productoDTO.setNombre(producto.getNombreProducto());
                productoDTO.setPrecio(producto.getPrecio());
                productoDTO.setStock(producto.getStock());
                productoDTO.setDescripcion(producto.getDescripcion());
                productoDTO.setCategoria(producto.getCategoria().getCategoria());
                productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
                productoDTO.setUnidad(producto.getUnidadMedida());
                productoDTO.setOrigen(producto.getOrigen());
                productoDTO.setImagen(producto.getUrlImagen());

                productosDTO.add(productoDTO);
            }
            return productosDTO;
        }

        else if (nombre != null && idCategoria != null) {
            List<Producto> productos = productoRepository.findByNombreProductoContainingIgnoreCaseAndCategoria_IdCategoria(nombre, idCategoria);
            List<ProductoDTO> productosDTO = new ArrayList<>();
            for (Producto producto : productos) {
                ProductoDTO productoDTO = new ProductoDTO();
                productoDTO.setId(producto.getSku());
                productoDTO.setNombre(producto.getNombreProducto());
                productoDTO.setPrecio(producto.getPrecio());
                productoDTO.setStock(producto.getStock());
                productoDTO.setDescripcion(producto.getDescripcion());
                productoDTO.setCategoria(producto.getCategoria().getCategoria());
                productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
                productoDTO.setUnidad(producto.getUnidadMedida());
                productoDTO.setOrigen(producto.getOrigen());
                productoDTO.setImagen(producto.getUrlImagen());

                productosDTO.add(productoDTO);
            }
            return productosDTO;

        }

        else {
            List<Producto> productos = productoRepository.findAll();
            List<ProductoDTO> productosDTO = new ArrayList<>();
            for (Producto producto : productos) {
                ProductoDTO productoDTO = new ProductoDTO();
                productoDTO.setId(producto.getSku());
                productoDTO.setNombre(producto.getNombreProducto());
                productoDTO.setPrecio(producto.getPrecio());
                productoDTO.setStock(producto.getStock());
                productoDTO.setDescripcion(producto.getDescripcion());
                productoDTO.setCategoria(producto.getCategoria().getCategoria());
                productoDTO.setCategoriaNombre(producto.getCategoria().getNombreCategoria());
                productoDTO.setUnidad(producto.getUnidadMedida());
                productoDTO.setOrigen(producto.getOrigen());
                productoDTO.setImagen(producto.getUrlImagen());

                productosDTO.add(productoDTO);
            }

            return productosDTO;
        }
    }


    @Transactional
    public Producto actualizarProducto(String sku, Producto productoDetalles) {
        return productoRepository.findById(sku).map(productoExistente -> {

            productoExistente.setNombreProducto(productoDetalles.getNombreProducto());
            productoExistente.setDescripcion(productoDetalles.getDescripcion());
            productoExistente.setPrecio(productoDetalles.getPrecio());
            productoExistente.setUnidadMedida(productoDetalles.getUnidadMedida());
            productoExistente.setStock(productoDetalles.getStock());
            productoExistente.setOrigen(productoDetalles.getOrigen());
            productoExistente.setCategoria(productoDetalles.getCategoria());
            productoExistente.setPrecio(productoDetalles.getPrecio());
            productoExistente.setUrlImagen(productoDetalles.getUrlImagen());


            if (productoDetalles.getCategoria() != null) {
                productoExistente.setCategoria(productoDetalles.getCategoria());
            }
            if (productoDetalles.getEstado() != null) {
                productoExistente.setEstado(productoDetalles.getEstado());
            }

            return productoRepository.save(productoExistente);
        }).orElse(null);
    }


    @Transactional
    public Producto actualizarStock(String sku, int cantidad) {
        return productoRepository.findById(sku).map(productoExistente -> {

            int nuevoStock = productoExistente.getStock() + cantidad;

            if (nuevoStock < 0) {
                throw new RuntimeException("Stock insuficiente para el producto: " + sku);
            }

            productoExistente.setStock(nuevoStock);
            return productoRepository.save(productoExistente);
        }).orElse(null);
    }

    @Transactional
    public boolean eliminarProducto(String sku) {
        if (productoRepository.existsById(sku)) {
            productoRepository.deleteById(sku);
            return true;
        }
        return false;
    }
}