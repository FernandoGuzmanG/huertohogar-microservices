package com.microservice.usuarios.service;

import com.microservice.usuarios.dto.*;
import com.microservice.usuarios.model.Enum.NombreRol;
import com.microservice.usuarios.model.EstadoUsuario;
import com.microservice.usuarios.model.Rol;
import com.microservice.usuarios.model.Usuario;
import com.microservice.usuarios.repository.EstadoUsuarioRepository;
import com.microservice.usuarios.repository.RolRepository;
import com.microservice.usuarios.repository.UsuarioRepository;
import com.microservice.usuarios.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private EstadoUsuarioRepository estadoUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UsuarioService usuarioService;


    @Test
    void login_Exitoso() {
        LoginRequest request = new LoginRequest("test@mail.com", "123456");
        
        Usuario usuarioMock = new Usuario();
        usuarioMock.setCorreo("test@mail.com");
        usuarioMock.setClave("encodedPassword");
        
        EstadoUsuario estado = new EstadoUsuario();
        estado.setNombreEstado("ACTIVO");
        usuarioMock.setEstado(estado); 

        when(usuarioRepository.findByCorreo("test@mail.com")).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches("123456", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken(usuarioMock)).thenReturn("dummy-token");

        LoginResponse response = usuarioService.login(request);

        assertNotNull(response);
        assertEquals("dummy-token", response.getToken());
        verify(jwtUtil).generateToken(usuarioMock);
    }

    @Test
    void login_UsuarioNoEncontrado() {
        LoginRequest request = new LoginRequest("noexiste@mail.com", "123456");
        when(usuarioRepository.findByCorreo(anyString())).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> usuarioService.login(request));
    }

    @Test
    void login_ClaveIncorrecta() {
        LoginRequest request = new LoginRequest("test@mail.com", "wrongPass");
        Usuario usuarioMock = new Usuario();
        usuarioMock.setClave("encodedPassword");

        when(usuarioRepository.findByCorreo("test@mail.com")).thenReturn(Optional.of(usuarioMock));
        when(passwordEncoder.matches("wrongPass", "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> usuarioService.login(request));
    }


    @Test
    void register_Exitoso() {
        RegisterRequest request = new RegisterRequest("Juan Perez", "juan@mail.com", "123456");
        
        Rol rolMock = new Rol();
        rolMock.setNombreRol(NombreRol.CLIENTE);
        
        EstadoUsuario estadoMock = new EstadoUsuario();
        estadoMock.setNombreEstado("ACTIVO");
        
        Usuario usuarioGuardado = new Usuario();
        usuarioGuardado.setIdUsuario(1L);
        usuarioGuardado.setCorreo("juan@mail.com");

        when(usuarioRepository.existsByCorreo(request.correo())).thenReturn(false);
        when(rolRepository.findByNombreRol(NombreRol.CLIENTE)).thenReturn(Optional.of(rolMock));
        when(estadoUsuarioRepository.findByNombreEstado("ACTIVO")).thenReturn(Optional.of(estadoMock));
        when(passwordEncoder.encode(request.clave())).thenReturn("hashedPass");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioGuardado);
        when(jwtUtil.generateToken(usuarioGuardado)).thenReturn("new-token");

        LoginResponse response = usuarioService.register(request);

        assertNotNull(response);
        assertEquals("new-token", response.getToken());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void register_CorreoYaExiste() {
        RegisterRequest request = new RegisterRequest("Juan", "existente@mail.com", "123456");
        when(usuarioRepository.existsByCorreo(request.correo())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> usuarioService.register(request));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void register_ClaveInvalida() {
        RegisterRequest request = new RegisterRequest("Juan", "juan@mail.com", "123");
        when(usuarioRepository.existsByCorreo(request.correo())).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> usuarioService.register(request));
    }


    @Test
    void obtenerPerfil_Exitoso() {
        Long id = 1L;
        Usuario user = new Usuario();
        user.setNombreCompleto("Test User");
        user.setBiografia("Bio test");
        user.setDireccion_entrega("Calle 123");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(user));

        UsuarioProfileDTO dto = usuarioService.obtenerPerfil(id);

        assertEquals("Test User", dto.getNombreCompleto());
        assertEquals("Bio test", dto.getBiografia());
        assertEquals("Calle 123", dto.getDireccionEntrega());
    }

    @Test
    void actualizarPerfil_Exitoso() {
        Long id = 1L;
        UpdateProfileRequestDTO request = new UpdateProfileRequestDTO();
        request.setNombreCompleto("Nuevo Nombre");

        Usuario userOriginal = new Usuario();
        userOriginal.setIdUsuario(id);
        userOriginal.setNombreCompleto("Viejo Nombre");
        userOriginal.setBiografia("Vieja Bio");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(userOriginal));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioProfileDTO resultado = usuarioService.actualizarPerfil(id, request);

        assertEquals("Nuevo Nombre", resultado.getNombreCompleto());
        assertEquals("Vieja Bio", resultado.getBiografia());
        verify(usuarioRepository).save(userOriginal);
    }


    @Test
    void cambiarClave_Exitoso() {
        Long id = 1L;
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setClaveActual("oldPass");
        request.setNuevaClave("newPass");
        request.setConfirmacionNuevaClave("newPass");

        Usuario user = new Usuario();
        user.setClave("hashedOldPass");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "hashedOldPass")).thenReturn(true);
        when(passwordEncoder.matches("newPass", "hashedOldPass")).thenReturn(false);
        when(passwordEncoder.encode("newPass")).thenReturn("hashedNewPass");

        usuarioService.cambiarClave(id, request);

        assertEquals("hashedNewPass", user.getClave());
        verify(usuarioRepository).save(user);
    }

    @Test
    void cambiarClave_ConfirmacionNoCoincide() {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setNuevaClave("pass1");
        request.setConfirmacionNuevaClave("pass2");

        assertThrows(RuntimeException.class, () -> usuarioService.cambiarClave(1L, request));
    }

    @Test
    void cambiarClave_ClaveActualIncorrecta() {
        Long id = 1L;
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setClaveActual("wrongOld");
        request.setNuevaClave("newPass");
        request.setConfirmacionNuevaClave("newPass");

        Usuario user = new Usuario();
        user.setClave("hashedOldPass");

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOld", "hashedOldPass")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> usuarioService.cambiarClave(id, request));
    }
}