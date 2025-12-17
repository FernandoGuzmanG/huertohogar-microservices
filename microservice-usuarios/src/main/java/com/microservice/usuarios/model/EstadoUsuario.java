package com.microservice.usuarios.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "estado_usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo para definir el estado actual de la cuenta del usuario (e.g., ACTIVO, INACTIVO, BLOQUEADO).")
public class EstadoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del estado.", example = "1")
    private Long idEstado;

    @Column(nullable = false, length = 30, unique = true)
    @Schema(description = "Nombre descriptivo del estado.", example = "ACTIVO")
    private String nombreEstado;

    @OneToMany(mappedBy = "estado", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Usuario> usuarios;
}