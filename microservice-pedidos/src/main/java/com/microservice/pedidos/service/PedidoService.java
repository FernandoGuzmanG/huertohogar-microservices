package com.microservice.pedidos.service;

import com.microservice.pedidos.client.CartFeignClient;
import com.microservice.pedidos.dto.CarritoResponseDTO;
import com.microservice.pedidos.dto.ItemCarritoResponseDTO;
import com.microservice.pedidos.model.DetallePedido;
import com.microservice.pedidos.model.EstadoPedido;
import com.microservice.pedidos.model.Pedido;
import com.microservice.pedidos.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private CartFeignClient cartFeignClient;

    @Transactional
    public Pedido crearPedidoDesdeCarrito(Long usuarioId, String direccionEnvio) {

        CarritoResponseDTO carrito = cartFeignClient.obtenerCarritoUsuario();

        if (carrito == null || carrito.getItems() == null || carrito.getItems().isEmpty()) {
            throw new RuntimeException("El carrito está vacío o no se pudo recuperar.");
        }

        Pedido pedido = Pedido.builder()
                .usuarioId(usuarioId)
                .direccionEnvio(direccionEnvio)
                .estado(EstadoPedido.PENDIENTE)
                .total(carrito.getSubtotalGlobal())
                .items(new ArrayList<>())
                .build();

        for (ItemCarritoResponseDTO itemDto : carrito.getItems()) {
            DetallePedido detalle = DetallePedido.builder()
                    .skuProducto(itemDto.getSku())
                    .nombreProducto(itemDto.getNombreProducto())
                    .precioUnitario(itemDto.getPrecioUnitarioActual())
                    .cantidad(itemDto.getCantidad())
                    .subtotal(itemDto.getMontoTotal())
                    .build();

            pedido.addDetalle(detalle);
        }

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        try {
            cartFeignClient.limpiarCarrito();
        } catch (Exception e) {
            System.err.println("Advertencia: No se pudo limpiar el carrito automáticamente: " + e.getMessage());
        }

        return pedidoGuardado;
    }

    public List<Pedido> obtenerPedidosPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioId(usuarioId);
    }
}