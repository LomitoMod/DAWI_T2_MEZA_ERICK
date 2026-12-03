package com.cibertec.dawit2.services;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;

import java.util.List;

public interface ILibroService {

    List<LibroResponseDTO> listar();

    LibroResponseDTO buscarPorId(Long id);

    LibroResponseDTO registrar(LibroRequestDTO dto);

    LibroResponseDTO actualizar(Long id, LibroRequestDTO dto);

    void eliminar(Long id);

    LibroResponseDTO reservar(Long id, ReservaRequestDTO dto);
}
