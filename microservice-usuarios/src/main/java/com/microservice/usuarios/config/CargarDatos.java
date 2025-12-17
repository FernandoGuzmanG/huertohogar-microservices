package com.microservice.usuarios.config;

import com.microservice.usuarios.model.Enum.NombreRol;
import com.microservice.usuarios.model.EstadoUsuario;
import com.microservice.usuarios.model.Rol;
import com.microservice.usuarios.model.Usuario;
import com.microservice.usuarios.repository.EstadoUsuarioRepository;
import com.microservice.usuarios.repository.RolRepository;
import com.microservice.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class CargarDatos {

    private final PasswordEncoder encoder;

    @Bean
    public CommandLineRunner seedData(
            RolRepository rolRepo,
            EstadoUsuarioRepository estadoUsuarioRepo,
            UsuarioRepository usuarioRepo
    ) {
        return args -> {
            for (NombreRol nombreRol : NombreRol.values()) {
                rolRepo.findByNombreRol(nombreRol)
                        .or(() -> Optional.of(rolRepo.save(new Rol(null, nombreRol, null))));
            }

            List<String> estados = List.of("ACTIVO", "INACTIVO", "SUSPENDIDO");
            for (String estado : estados) {
                estadoUsuarioRepo.findByNombreEstado(estado)
                        .or(() -> Optional.of(estadoUsuarioRepo.save(new EstadoUsuario(null, estado, null))));
            }

            if (usuarioRepo.findByCorreo("ferguzq@gmail.com").isEmpty()) {
                Usuario usuarioPrueba = new Usuario();
                usuarioPrueba.setNombreCompleto("Cliente de Prueba");
                usuarioPrueba.setCorreo("ferguzq@gmail.com");

                usuarioPrueba.setClave(encoder.encode("123456"));

                usuarioPrueba.setBiografia("Usuario creado para pruebas de integración.");
                usuarioPrueba.setDireccion_entrega("Calle Falsa 123");
                usuarioPrueba.setRol(rolRepo.findByNombreRol(NombreRol.CLIENTE).get());
                usuarioPrueba.setEstado(estadoUsuarioRepo.findByNombreEstado("ACTIVO").get());
                usuarioRepo.save(usuarioPrueba);
            }
        };
    }
}
