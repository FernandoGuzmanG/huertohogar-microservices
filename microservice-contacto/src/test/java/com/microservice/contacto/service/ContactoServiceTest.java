package com.microservice.contacto.service;

import com.microservice.contacto.dto.ContactoRequestDTO;
import com.microservice.contacto.model.Contacto;
import com.microservice.contacto.repository.ContactoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactoServiceTest {

    @Mock
    private ContactoRepository contactoRepository;

    @InjectMocks
    private ContactoService contactoService;

    @Test
    void registrarContacto_Exitoso() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("Juan Pérez");
        dto.setEmail("juan@example.com");
        dto.setAsunto("Consulta de Producto");
        dto.setMensaje("Hola, quisiera saber stock.");

        contactoService.registrarContacto(dto);

        verify(contactoRepository, times(1)).save(any(Contacto.class));

        ArgumentCaptor<Contacto> captor = ArgumentCaptor.forClass(Contacto.class);
        verify(contactoRepository).save(captor.capture());

        Contacto contactoGuardado = captor.getValue();
        assertEquals("Juan Pérez", contactoGuardado.getNombre());
        assertEquals("juan@example.com", contactoGuardado.getCorreoElectronico());
        assertEquals("Consulta de Producto", contactoGuardado.getAsunto());
        assertEquals("Hola, quisiera saber stock.", contactoGuardado.getMensaje());
    }


    @Test
    void registrarContacto_NombreInvalido() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("");
        dto.setEmail("valid@mail.com");
        dto.setAsunto("Asunto");
        dto.setMensaje("Mensaje");

        assertThrows(IllegalArgumentException.class, () -> contactoService.registrarContacto(dto));
        verify(contactoRepository, never()).save(any());
    }

    @Test
    void registrarContacto_EmailNull() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("Juan");
        dto.setEmail(null);
        dto.setAsunto("Asunto");
        dto.setMensaje("Mensaje");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                contactoService.registrarContacto(dto)
        );
        assertEquals("Todos los campos (nombre, correo, asunto, mensaje) son obligatorios.", ex.getMessage());
        verify(contactoRepository, never()).save(any());
    }

    @Test
    void registrarContacto_AsuntoVacio() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("Juan");
        dto.setEmail("juan@mail.com");
        dto.setAsunto("   ");
        dto.setMensaje("Mensaje");

        assertThrows(IllegalArgumentException.class, () -> contactoService.registrarContacto(dto));
        verify(contactoRepository, never()).save(any());
    }

    @Test
    void registrarContacto_MensajeVacio() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("Juan");
        dto.setEmail("juan@mail.com");
        dto.setAsunto("Asunto");
        dto.setMensaje("");

        assertThrows(IllegalArgumentException.class, () -> contactoService.registrarContacto(dto));
        verify(contactoRepository, never()).save(any());
    }
}