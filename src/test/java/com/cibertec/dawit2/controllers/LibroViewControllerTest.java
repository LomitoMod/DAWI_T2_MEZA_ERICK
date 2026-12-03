package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.exceptions.IsbnDuplicadoException;
import com.cibertec.dawit2.exceptions.LibroNoEncontradoException;
import com.cibertec.dawit2.exceptions.SinStockException;
import com.cibertec.dawit2.services.ILibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest({LibroViewController.class, InicioController.class})
class LibroViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ILibroService iLibroService;

    private LibroResponseDTO respuesta() {
        return LibroResponseDTO.builder()
                .id(1L)
                .titulo("Platero y yo")
                .autor("Juan Ramón Jiménez")
                .isbn("9788426138149")
                .stock(5)
                .build();
    }

    @Test
    void inicioRedirigeAlListado() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void listarMuestraLaTabla() throws Exception {
        when(iLibroService.listar()).thenReturn(List.of(respuesta()));

        mockMvc.perform(get("/libros"))
                .andExpect(status().isOk())
                .andExpect(view().name("libros/lista"))
                .andExpect(model().attributeExists("libros"));
    }

    @Test
    void nuevoMuestraElFormulario() throws Exception {
        mockMvc.perform(get("/libros/nuevo"))
                .andExpect(status().isOk())
                .andExpect(view().name("libros/formulario"));
    }

    @Test
    void guardarValidoRedirige() throws Exception {
        when(iLibroService.registrar(any())).thenReturn(respuesta());

        mockMvc.perform(post("/libros/guardar")
                        .param("titulo", "Platero y yo")
                        .param("autor", "Juan Ramón Jiménez")
                        .param("isbn", "9788426138149")
                        .param("stock", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void guardarInvalidoDevuelveElFormulario() throws Exception {
        mockMvc.perform(post("/libros/guardar")
                        .param("titulo", "")
                        .param("autor", "")
                        .param("isbn", "123")
                        .param("stock", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("libros/formulario"));
    }

    @Test
    void guardarDuplicadoDevuelveElFormulario() throws Exception {
        when(iLibroService.registrar(any()))
                .thenThrow(new IsbnDuplicadoException("9788426138149"));

        mockMvc.perform(post("/libros/guardar")
                        .param("titulo", "Platero y yo")
                        .param("autor", "Juan Ramón Jiménez")
                        .param("isbn", "9788426138149")
                        .param("stock", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("libros/formulario"));
    }

    @Test
    void editarMuestraElFormulario() throws Exception {
        when(iLibroService.buscarPorId(1L)).thenReturn(respuesta());

        mockMvc.perform(get("/libros/editar/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("libros/formulario"));
    }

    @Test
    void editarNoExisteRedirige() throws Exception {
        when(iLibroService.buscarPorId(99L)).thenThrow(new LibroNoEncontradoException(99L));

        mockMvc.perform(get("/libros/editar/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void actualizarValidoRedirige() throws Exception {
        when(iLibroService.actualizar(eq(1L), any())).thenReturn(respuesta());

        mockMvc.perform(post("/libros/actualizar/1")
                        .param("titulo", "Platero y yo")
                        .param("autor", "Juan Ramón Jiménez")
                        .param("isbn", "9788426138149")
                        .param("stock", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void eliminarRedirige() throws Exception {
        mockMvc.perform(post("/libros/eliminar/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void reservarRedirige() throws Exception {
        when(iLibroService.reservar(eq(1L), any())).thenReturn(respuesta());

        mockMvc.perform(post("/libros/reservar/1").param("cantidad", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }

    @Test
    void reservarSinStockRedirigeConError() throws Exception {
        when(iLibroService.reservar(eq(8L), any())).thenThrow(new SinStockException(8L));

        mockMvc.perform(post("/libros/reservar/8").param("cantidad", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libros"));
    }
}
