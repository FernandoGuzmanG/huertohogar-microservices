package com.microservice.resenas.service;

import com.microservice.resenas.client.ProductoFeignClient;
import com.microservice.resenas.client.UsuarioFeignClient;
import com.microservice.resenas.dto.ProductoDTO;
import com.microservice.resenas.dto.ResenaEstadisticasDTO;
import com.microservice.resenas.dto.ResenaResponseDTO;
import com.microservice.resenas.dto.UsuarioDTO;
import com.microservice.resenas.model.Resena;
import com.microservice.resenas.repository.ResenaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResenaService {

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private ProductoFeignClient productoFeignClient;

    @Autowired
    private UsuarioFeignClient usuarioFeignClient;

    // --- 1. REGISTRAR UNA NUEVA RESEÑA (POST) ---

    @Transactional
    public Resena registrarResena(String sku, Long idUsuario, Integer calificacion, String comentario) {

        // 1. Validación de Reglas de Negocio
        if (calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 5.");
        }

        // 2. Validación de Existencia de Producto (Verificación Externa)
        verificarExistenciaProducto(sku);

        Resena nuevaResena = new Resena();
        nuevaResena.setSkuProducto(sku);
        nuevaResena.setIdUsuario(idUsuario);
        nuevaResena.setCalificacion(calificacion);
        nuevaResena.setComentario(comentario);

        return resenaRepository.save(nuevaResena);
    }


    public List<ResenaResponseDTO> obtenerResenasPorProducto(String sku) {
        List<Resena> resenas = resenaRepository.findBySkuProducto(sku);

        return resenas.stream().map(resena -> {
            ResenaResponseDTO dto = new ResenaResponseDTO();

            dto.setId(resena.getId());
            dto.setSkuProducto(resena.getSkuProducto());
            dto.setIdUsuario(resena.getIdUsuario());
            dto.setCalificacion(resena.getCalificacion());
            dto.setComentario(resena.getComentario());
            dto.setFechaCreacion(resena.getFechaCreacion());

            try {
                UsuarioDTO usuarioDto = usuarioFeignClient.obtenerNombreUsuario(resena.getIdUsuario());
                dto.setNombreUsuario(usuarioDto.getNombreCompleto());
            } catch (Exception e) {
                dto.setNombreUsuario("Usuario Desconocido");
            }

            return dto;
        }).collect(Collectors.toList());
    }


    public ResenaEstadisticasDTO obtenerEstadisticasPorProducto(String sku) {

        verificarExistenciaProducto(sku);

        Double promedioBruto = resenaRepository.calcularPromedioPorProducto(sku);

        Integer count = resenaRepository.countBySkuProducto(sku);

        Double promedioSeguro = (promedioBruto != null) ? promedioBruto : 0.0;

        ResenaEstadisticasDTO resenaEstadisticasDTO = new ResenaEstadisticasDTO();
        resenaEstadisticasDTO.setSkuProducto(sku);
        resenaEstadisticasDTO.setPromedioCalificacion(promedioSeguro);
        resenaEstadisticasDTO.setTotalResenas(count);

        return resenaEstadisticasDTO;
    }

    private void verificarExistenciaProducto(String sku) {
        try {
            ProductoDTO producto = productoFeignClient.obtenerProductoPorSku(sku);

            if (producto == null || producto.getId() == null) {
                throw new RuntimeException("El Microservicio de Productos no devolvió datos válidos para el SKU: " + sku);
            }
        } catch (feign.FeignException.NotFound e) {
            throw new RuntimeException("Producto con SKU " + sku + " no encontrado en el Microservicio de Productos.", e);
        } catch (Exception e) {
            throw new RuntimeException("Error al conectar con el Microservicio de Productos: " + e.getMessage(), e);
        }
    }
}
