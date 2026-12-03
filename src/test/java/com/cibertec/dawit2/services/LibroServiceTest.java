package com.cibertec.dawit2.services;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;
import com.cibertec.dawit2.entity.LibroEntity;
import com.cibertec.dawit2.exceptions.CantidadInvalidaException;
import com.cibertec.dawit2.exceptions.IsbnDuplicadoException;
import com.cibertec.dawit2.exceptions.LibroNoEncontradoException;
import com.cibertec.dawit2.exceptions.SinStockException;
import com.cibertec.dawit2.exceptions.StockInsuficienteException;
import com.cibertec.dawit2.repositories.ILibroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private ILibroRepository iLibroRepository;

    @InjectMocks
    private LibroService libroService;

    private LibroEntity libro() {
        return LibroEntity.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    private LibroRequestDTO request() {
        return LibroRequestDTO.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void listarDevuelveTodo() {
        when(iLibroRepository.findAll()).thenReturn(List.of(libro()));

        List<LibroResponseDTO> lista = libroService.listar();

        assertEquals(1, lista.size());
        assertEquals("Clean Code", lista.get(0).getTitulo());
    }

    @Test
    void buscarPorIdExiste() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libro()));

        LibroResponseDTO dto = libroService.buscarPorId(1L);

        assertEquals(1L, dto.getId());
        assertEquals("9780132350884", dto.getIsbn());
    }

    @Test
    void buscarPorIdNoExisteDa404() {
        when(iLibroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class, () -> libroService.buscarPorId(99L));
    }

    @Test
    void registrarGuardaCuandoIsbnEsNuevo() {
        when(iLibroRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(iLibroRepository.save(any())).thenReturn(libro());

        LibroResponseDTO dto = libroService.registrar(request());

        assertEquals("Clean Code", dto.getTitulo());
        verify(iLibroRepository).save(any());
    }

    @Test
    void registrarConIsbnRepetidoDa409() {
        when(iLibroRepository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class, () -> libroService.registrar(request()));
    }

    @Test
    void actualizarCambiaDatos() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libro()));
        when(iLibroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(false);
        when(iLibroRepository.save(any())).thenReturn(libro());

        LibroResponseDTO dto = libroService.actualizar(1L, request());

        assertEquals("Clean Code", dto.getTitulo());
    }

    @Test
    void actualizarNoExisteDa404() {
        when(iLibroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class, () -> libroService.actualizar(99L, request()));
    }

    @Test
    void actualizarConIsbnDeOtroLibroDa409() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libro()));
        when(iLibroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class, () -> libroService.actualizar(1L, request()));
    }

    @Test
    void eliminarBorraCuandoExiste() {
        when(iLibroRepository.existsById(1L)).thenReturn(true);

        libroService.eliminar(1L);

        verify(iLibroRepository).deleteById(1L);
    }

    @Test
    void eliminarNoExisteDa404() {
        when(iLibroRepository.existsById(99L)).thenReturn(false);

        assertThrows(LibroNoEncontradoException.class, () -> libroService.eliminar(99L));
    }

    @Test
    void reservarDescuentaStock() {
        LibroEntity conStock = libro();
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(conStock));
        when(iLibroRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ReservaRequestDTO reserva = ReservaRequestDTO.builder().cantidad(3).build();
        LibroResponseDTO dto = libroService.reservar(1L, reserva);

        assertEquals(7, dto.getStock());
    }

    @Test
    void reservarLibroNoExisteDa404() {
        when(iLibroRepository.findById(99L)).thenReturn(Optional.empty());

        ReservaRequestDTO reserva = ReservaRequestDTO.builder().cantidad(1).build();
        assertThrows(LibroNoEncontradoException.class, () -> libroService.reservar(99L, reserva));
    }

    @Test
    void reservarConCantidadCeroDa400() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libro()));

        ReservaRequestDTO reserva = ReservaRequestDTO.builder().cantidad(0).build();
        assertThrows(CantidadInvalidaException.class, () -> libroService.reservar(1L, reserva));
    }

    @Test
    void reservarSinStockDa409() {
        LibroEntity vacio = LibroEntity.builder()
                .id(2L).titulo("Agotado").autor("Anonimo")
                .isbn("9789871486915").stock(0).build();
        when(iLibroRepository.findById(2L)).thenReturn(Optional.of(vacio));

        ReservaRequestDTO reserva = ReservaRequestDTO.builder().cantidad(1).build();
        assertThrows(SinStockException.class, () -> libroService.reservar(2L, reserva));
    }

    @Test
    void reservarMasDeLoQueHayDa422() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libro()));

        ReservaRequestDTO reserva = ReservaRequestDTO.builder().cantidad(100).build();
        assertThrows(StockInsuficienteException.class, () -> libroService.reservar(1L, reserva));
    }
}
