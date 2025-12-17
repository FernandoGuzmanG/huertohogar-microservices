package com.microservice.productos.repository;

import com.microservice.productos.model.EstadoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstadoProductoRepository extends JpaRepository<EstadoProducto, Long> {
    Optional<EstadoProducto> findByNombreEstado(String nombreEstado);
}