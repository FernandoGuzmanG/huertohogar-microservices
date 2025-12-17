package com.microservice.pedidos.repository;

import com.microservice.pedidos.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    // Por ahora no necesitamos métodos personalizados
}