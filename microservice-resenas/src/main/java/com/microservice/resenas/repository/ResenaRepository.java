package com.microservice.resenas.repository;

import com.microservice.resenas.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {

    List<Resena> findBySkuProducto(String skuProducto);

    @Query(value = "SELECT AVG(calificacion) FROM resena WHERE sku_producto = :sku", nativeQuery = true)
    Double calcularPromedioPorProducto(String sku);

    Integer countBySkuProducto(String skuProducto);
}