package com.microservice.productos.repository;

import com.microservice.productos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findByNombreProductoContainingIgnoreCase(String nombre);
    List<Producto> findByNombreProductoContainingIgnoreCaseAndCategoria_IdCategoria(String nombre, Long idCategoria);
    List<Producto> findByCategoria_IdCategoria(Long idCategoria);
}
