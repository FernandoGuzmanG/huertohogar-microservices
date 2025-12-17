package com.microservice.contacto.service;

import com.microservice.contacto.dto.ContactoRequestDTO;
import com.microservice.contacto.model.Contacto;
import com.microservice.contacto.repository.ContactoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ContactoService {

    @Autowired
    private ContactoRepository contactoRepository;

    @Transactional
    public void registrarContacto(ContactoRequestDTO requestDTO) {
        if (requestDTO.getNombre() == null || requestDTO.getNombre().trim().isEmpty() ||
                requestDTO.getEmail() == null || requestDTO.getEmail().trim().isEmpty() ||
                requestDTO.getAsunto() == null || requestDTO.getAsunto().trim().isEmpty() ||
                requestDTO.getMensaje() == null || requestDTO.getMensaje().trim().isEmpty()){

            throw new IllegalArgumentException("Todos los campos (nombre, correo, asunto, mensaje) son obligatorios.");
        }

        Contacto contacto = new Contacto();
        contacto.setNombre(requestDTO.getNombre());
        contacto.setAsunto(requestDTO.getAsunto());
        contacto.setCorreoElectronico(requestDTO.getEmail());
        contacto.setMensaje(requestDTO.getMensaje());

        contactoRepository.save(contacto);
    }

}