package com.microservice.resenas.client;

import com.microservice.resenas.dto.UsuarioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "microservice-usuarios")
public interface UsuarioFeignClient {

    @GetMapping("/api/usuarios/nombre/{id}")
    UsuarioDTO obtenerNombreUsuario(@PathVariable("id") Long idUsuario);
}
