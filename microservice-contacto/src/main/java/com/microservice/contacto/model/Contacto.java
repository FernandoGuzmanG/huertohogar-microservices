package com.microservice.contacto.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "contacto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo principal de la entidad Contacto, representando un mensaje enviado por un usuario a través del formulario de contacto.")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del mensaje de contacto.", example = "1")
    private Long idContacto;

    @Column(name = "nombre", length = 100, nullable = false)
    @Schema(description = "Nombre de la persona que envía el mensaje.", example = "Ana María López")
    private String nombre;

    @Column(name = "correo_electronico", length = 100, nullable = false)
    @Schema(description = "Correo electrónico de contacto.", example = "ana.lopez@mail.com")
    private String correoElectronico;

    @Column(name = "asunto", nullable = false, length = 100)
    @Schema(description = "Asunto del mensaje.", example = "¿Cómo puedo solicitar un producto que no está en el catálogo?")
    private String asunto;

    @Column(name = "mensaje", nullable = false, length = 300)
    @Schema(description = "Contenido del mensaje.", example = "Una amiga me dijo que tenían productos en venta que no están en el catálogo, como lo compro?")
    private String mensaje;

    @Column(name = "fecha_registro", nullable = false)
    @Schema(description = "Fecha y hora en que se registró el mensaje.", example = "2025-11-26T15:00:00")
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
    }
}
