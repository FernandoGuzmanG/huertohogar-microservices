package com.microservice.usuarios.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.microservice.usuarios.model.Enum.NombreRol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "rol")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo para definir los roles de los usuarios en el sistema (e.g., CLIENTE, ADMIN).")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del rol.", example = "1")
    private Long idRol;

    @Column(unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    @Schema(description = "Nombre del rol (Enum).", example = "CLIENTE", allowableValues = {"CLIENTE", "ADMIN"})
    private NombreRol nombreRol; // Asumo que tienes la clase NombreRol Enum

    @OneToMany(mappedBy = "rol", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Usuario> usuarios;
}