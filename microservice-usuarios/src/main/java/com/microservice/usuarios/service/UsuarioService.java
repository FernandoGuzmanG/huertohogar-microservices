package com.microservice.usuarios.service;

import com.microservice.usuarios.dto.*;
import com.microservice.usuarios.model.Enum.NombreRol;
import com.microservice.usuarios.model.Usuario;
import com.microservice.usuarios.repository.EstadoUsuarioRepository;
import com.microservice.usuarios.repository.RolRepository;
import com.microservice.usuarios.repository.UsuarioRepository;
import com.microservice.usuarios.model.Rol;
import com.microservice.usuarios.model.EstadoUsuario;
import com.microservice.usuarios.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private RolRepository rolRepository;
    @Autowired
    private EstadoUsuarioRepository estadoUsuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;


    private String hashClave(String clave) {
        return passwordEncoder.encode(clave);
    }

    public LoginResponse login(LoginRequest request) {
        Usuario user = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.clave(), user.getClave())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        if (!user.isEnabled()) {
            throw new DisabledException("Usuario inactivo");
        }

        String token = jwtUtil.generateToken(user);
        LoginResponse loginResponse = new LoginResponse(token);

        return loginResponse;
    }

    public LoginResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new IllegalArgumentException("Correo ya registrado");
        }

        if (request.clave().length() < 6 || request.clave().length() > 16){
            throw new BadCredentialsException("La contraseña debe tener entre 6 y 16 carácteres");
        }

        Rol rolCliente = rolRepository.findByNombreRol(NombreRol.CLIENTE)
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

        EstadoUsuario estadoUsuarioActivo = estadoUsuarioRepository.findByNombreEstado("ACTIVO")
                .orElseThrow(() -> new RuntimeException("Estado ACTIVO no encontrado"));

        Usuario nuevo = new Usuario();
        nuevo.setCorreo(request.correo());
        nuevo.setClave(passwordEncoder.encode(request.clave()));
        nuevo.setNombreCompleto(request.nombreCompleto());
        nuevo.setRol(rolCliente);
        nuevo.setEstado(estadoUsuarioActivo);

        Usuario usuarioGuardado = usuarioRepository.save(nuevo);

        String token = jwtUtil.generateToken(usuarioGuardado);

        return new LoginResponse(token);
    }

    @Transactional(readOnly = true)
    public UsuarioProfileDTO obtenerPerfil(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        UsuarioProfileDTO profileDTO = new UsuarioProfileDTO();
        profileDTO.setNombreCompleto(usuario.getNombreCompleto());
        profileDTO.setBiografia(usuario.getBiografia());
        profileDTO.setDireccionEntrega(usuario.getDireccion_entrega());

        return profileDTO;
    }

    @Transactional
    public UsuarioProfileDTO actualizarPerfil(Long idUsuario, UpdateProfileRequestDTO requestDTO) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (requestDTO.getNombreCompleto() != null) {
            usuario.setNombreCompleto(requestDTO.getNombreCompleto());
        }
        if (requestDTO.getBiografia() != null) {
            usuario.setBiografia(requestDTO.getBiografia());
        }
        if (requestDTO.getDireccionEntrega() != null) {
            usuario.setDireccion_entrega(requestDTO.getDireccionEntrega());
        }

        Usuario actualizado = usuarioRepository.save(usuario);

        return obtenerPerfil(actualizado.getIdUsuario());
    }

    @Transactional
    public void cambiarClave(Long idUsuario, ChangePasswordRequestDTO requestDTO) {

        if (requestDTO.getNuevaClave() == null || requestDTO.getNuevaClave().isEmpty()) {
            throw new IllegalArgumentException("La nueva clave no puede estar vacía.");
        }

        if (!requestDTO.getNuevaClave().equals(requestDTO.getConfirmacionNuevaClave())) {
            throw new RuntimeException("La nueva clave y la confirmación no coinciden.");
        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (!passwordEncoder.matches(requestDTO.getClaveActual(), usuario.getClave())) {
            throw new RuntimeException("La clave actual ingresada es incorrecta.");
        }

        if (passwordEncoder.matches(requestDTO.getNuevaClave(), usuario.getClave())) {
            throw new RuntimeException("La nueva clave debe ser diferente de la clave actual.");
        }

        String claveHasheada = hashClave(requestDTO.getNuevaClave());
        usuario.setClave(claveHasheada);

        usuarioRepository.save(usuario);
    }

    public UsuarioDTO buscarNombreUsuario(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        UsuarioDTO dto = new UsuarioDTO();
        dto.setNombreCompleto(usuario.getNombreCompleto());

        return dto;
    }
}