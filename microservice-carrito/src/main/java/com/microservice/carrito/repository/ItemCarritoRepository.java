package com.microservice.carrito.repository;

import com.microservice.carrito.model.ItemCarrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    Optional<ItemCarrito> findByCarrito_IdUsuarioAndSku(Long idUsuario, String sku);
    List<ItemCarrito> findByCarrito_IdUsuario(Long idUsuario);
    void deleteByCarrito_IdUsuario(Long idUsuario);
}
