package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;
import com.cibertec.dawit2.entity.LibroEntity;
import com.cibertec.dawit2.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// prueba la API completa tal como la define el swagger
@SpringBootTest
@AutoConfigureMockMvc
class LibroApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ILibroRepository iLibroRepository;

    @BeforeEach
    void limpiar() {
        iLibroRepository.deleteAll();
    }

    // libro base igual al ejemplo del swagger
    private LibroEntity guardarLibro() {
        return iLibroRepository.save(LibroEntity.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build());
    }

    private String libroValidoJson() throws Exception {
        return objectMapper.writeValueAsString(LibroRequestDTO.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build());
    }

    @Test
    void registrarValidoDevuelve201() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(libroValidoJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void registrarInvalidoDevuelve400() throws Exception {
        // titulo vacio, isbn corto y stock negativo
        String json = "{\"titulo\":\"\",\"autor\":\"\",\"isbn\":\"123\",\"stock\":-1}";

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registrarIsbnRepetidoDevuelve409() throws Exception {
        guardarLibro();

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(libroValidoJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void listarDevuelve200() throws Exception {
        guardarLibro();

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"));
    }

    @Test
    void buscarPorIdDevuelve200y404() throws Exception {
        LibroEntity libro = guardarLibro();

        mockMvc.perform(get("/api/libros/" + libro.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780132350884"));

        mockMvc.perform(get("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarDevuelve200() throws Exception {
        LibroEntity libro = guardarLibro();
        String json = objectMapper.writeValueAsString(LibroRequestDTO.builder()
                .titulo("Clean Code 2").autor("Robert C. Martin")
                .isbn("9780132350884").stock(7).build());

        mockMvc.perform(put("/api/libros/" + libro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code 2"));
    }

    @Test
    void actualizarCasosDeError() throws Exception {
        guardarLibro();
        String json = objectMapper.writeValueAsString(LibroRequestDTO.builder()
                .titulo("Otro").autor("Otro")
                .isbn("9780132350884").stock(5).build());

        // 404: no existe
        mockMvc.perform(put("/api/libros/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());

        // 400: datos malos
        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"autor\":\"\",\"isbn\":\"x\",\"stock\":-2}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarConIsbnDeOtroLibroDevuelve409() throws Exception {
        guardarLibro();
        LibroEntity otro = iLibroRepository.save(LibroEntity.builder()
                .titulo("Otro").autor("Otro")
                .isbn("9781617297571").stock(5).build());
        String json = objectMapper.writeValueAsString(LibroRequestDTO.builder()
                .titulo("Otro").autor("Otro")
                .isbn("9780132350884").stock(5).build());

        mockMvc.perform(put("/api/libros/" + otro.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void eliminarDevuelve204y404() throws Exception {
        LibroEntity libro = guardarLibro();

        mockMvc.perform(delete("/api/libros/" + libro.getId()))
                .andExpect(status().isNoContent());

        // ya se borro -> 404
        mockMvc.perform(delete("/api/libros/" + libro.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void reservaValidaDevuelve200YDescuenta() throws Exception {
        LibroEntity libro = guardarLibro();
        String json = objectMapper.writeValueAsString(
                ReservaRequestDTO.builder().cantidad(3).build());

        // stock 10 - 3 = 7 (igual que el ejemplo del swagger)
        mockMvc.perform(post("/api/libros/" + libro.getId() + "/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void reservaCantidadNegativaDevuelve400() throws Exception {
        LibroEntity libro = guardarLibro();

        mockMvc.perform(post("/api/libros/" + libro.getId() + "/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reservaMayorAlStockDevuelve422() throws Exception {
        LibroEntity libro = guardarLibro();

        mockMvc.perform(post("/api/libros/" + libro.getId() + "/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":100}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void reservaSinStockDevuelve409() throws Exception {
        LibroEntity vacio = iLibroRepository.save(LibroEntity.builder()
                .titulo("Agotado").autor("Anonimo")
                .isbn("9789871486915").stock(0).build());

        mockMvc.perform(post("/api/libros/" + vacio.getId() + "/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reservaLibroNoExisteDevuelve404() throws Exception {
        mockMvc.perform(post("/api/libros/999/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/nada"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void errorTieneFormatoDelSwagger() throws Exception {
        // timestamp, status, error, message, path
        mockMvc.perform(get("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/libros/999"));
    }
}
