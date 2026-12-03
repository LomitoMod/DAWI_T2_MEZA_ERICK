package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;
import com.cibertec.dawit2.exceptions.LibroNoEncontradoException;
import com.cibertec.dawit2.services.ILibroService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ILibroService iLibroService;

    private LibroResponseDTO respuesta() {
        return LibroResponseDTO.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void listarRetorna200() throws Exception {
        when(iLibroService.listar()).thenReturn(List.of(respuesta()));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"));
    }

    @Test
    void buscarPorIdRetorna200() throws Exception {
        when(iLibroService.buscarPorId(1L)).thenReturn(respuesta());

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780132350884"));
    }

    @Test
    void buscarPorIdNoExisteRetorna404() throws Exception {
        when(iLibroService.buscarPorId(99L)).thenThrow(new LibroNoEncontradoException(99L));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrarRetorna201() throws Exception {
        LibroRequestDTO body = LibroRequestDTO.builder()
                .titulo("Clean Code").autor("Robert C. Martin")
                .isbn("9780132350884").stock(10).build();
        when(iLibroService.registrar(any())).thenReturn(respuesta());

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void registrarConDatosMalosRetorna400() throws Exception {
        // titulo vacio, isbn corto y stock negativo
        String json = "{\"titulo\":\"\",\"autor\":\"\",\"isbn\":\"123\",\"stock\":-1}";

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarRetorna200() throws Exception {
        LibroRequestDTO body = LibroRequestDTO.builder()
                .titulo("Clean Code").autor("Robert C. Martin")
                .isbn("9780132350884").stock(7).build();
        when(iLibroService.actualizar(eq(1L), any())).thenReturn(respuesta());

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    void eliminarRetorna204() throws Exception {
        mockMvc.perform(delete("/api/libros/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void reservarRetorna200() throws Exception {
        LibroResponseDTO conDescuento = LibroResponseDTO.builder()
                .id(1L).titulo("Clean Code").autor("Robert C. Martin")
                .isbn("9780132350884").stock(7).build();
        when(iLibroService.reservar(eq(1L), any())).thenReturn(conDescuento);

        ReservaRequestDTO body = ReservaRequestDTO.builder().cantidad(3).build();
        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void reservarConCantidadNegativaRetorna400() throws Exception {
        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":-5}"))
                .andExpect(status().isBadRequest());
    }
}
