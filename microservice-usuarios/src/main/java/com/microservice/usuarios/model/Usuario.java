package com.microservice.usuarios.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo principal de la entidad Usuario, incluyendo datos de perfil y credenciales.")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único del usuario.", example = "15")
    private Long idUsuario;

    @Column(length = 50, nullable = false)
    @Schema(description = "Nombre completo del usuario.", example = "Juan Pérez")
    private String nombreCompleto;

    @Column(length = 30, nullable = false, unique = true)
    @Schema(description = "Correo electrónico único (usado para el login).", example = "juan.perez@mail.com")
    private String correo;

    @Column(nullable = false)
    @Schema(description = "Contraseña hasheada (BCrypt) del usuario.", example = "$2a$10$T8Z.3W2fJ.P8xQ7u5k1y.eZ4bN0t0m")
    private String clave;

    @Column(length = 300)
    @Schema(description = "Biografía o descripción corta del usuario.", example = "Cliente frecuente de HuertoHogar.")
    private String biografia;

    @Column(length = 50)
    @Schema(description = "Dirección principal de entrega.", example = "Av. Principal 123")
    private String direccion_entrega;

    @ManyToOne
    @JoinColumn(name = "id_rol")
    @JsonIgnoreProperties("usuarios")
    @Schema(description = "Rol de acceso asociado al usuario.", implementation = Rol.class)
    private Rol rol;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    @JsonIgnoreProperties("usuarios")
    @Schema(description = "Estado actual de la cuenta del usuario.", implementation = EstadoUsuario.class)
    private EstadoUsuario estado;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(() -> "ROLE_" + rol.getNombreRol().name());
    }

    @Override
    public String getPassword() {
        return clave;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return estado != null && estado.getNombreEstado().equalsIgnoreCase("ACTIVO");
    }
}