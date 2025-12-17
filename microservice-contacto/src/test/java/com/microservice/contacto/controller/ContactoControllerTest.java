package com.microservice.contacto.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.contacto.dto.ContactoRequestDTO;
import com.microservice.contacto.service.ContactoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ContactoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContactoService contactoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void enviarMensaje_Exitoso() throws Exception {
        ContactoRequestDTO requestDTO = new ContactoRequestDTO();
        requestDTO.setNombre("Juan");
        requestDTO.setEmail("juan@mail.com");
        requestDTO.setAsunto("Duda");
        requestDTO.setMensaje("Hola");

        doNothing().when(contactoService).registrarContacto(any(ContactoRequestDTO.class));

        mockMvc.perform(post("/api/contacto/enviar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Mensaje de contacto registrado correctamente."));
    }


    @Test
    void enviarMensaje_DatosInvalidos() throws Exception {
        ContactoRequestDTO requestDTO = new ContactoRequestDTO();

        doThrow(new IllegalArgumentException("Todos los campos son obligatorios."))
                .when(contactoService).registrarContacto(any(ContactoRequestDTO.class));

        mockMvc.perform(post("/api/contacto/enviar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Todos los campos son obligatorios."));
    }


    @Test
    void enviarMensaje_ErrorInterno() throws Exception {
        ContactoRequestDTO requestDTO = new ContactoRequestDTO();
        requestDTO.setNombre("Juan");

        doThrow(new RuntimeException("Error de conexión a BD"))
                .when(contactoService).registrarContacto(any(ContactoRequestDTO.class));

        mockMvc.perform(post("/api/contacto/enviar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(containsString("Error interno al registrar el mensaje")));
    }
}