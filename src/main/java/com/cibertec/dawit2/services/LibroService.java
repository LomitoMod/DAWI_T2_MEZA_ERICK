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
import com.cibertec.dawit2.mappers.LibroMapper;
import com.cibertec.dawit2.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {

    private final ILibroRepository iLibroRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponseDTO> listar() {
        return iLibroRepository.findAll()
                .stream()
                .map(LibroMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponseDTO buscarPorId(Long id) {
        return iLibroRepository.findById(id)
                .map(LibroMapper::toResponse)
                .orElseThrow(() -> new LibroNoEncontradoException(id));
    }

    @Override
    @Transactional
    public LibroResponseDTO registrar(LibroRequestDTO dto) {
        validarIsbnDisponible(dto.getIsbn().trim(), null);
        LibroEntity nuevo = LibroMapper.toEntity(dto);
        return LibroMapper.toResponse(iLibroRepository.save(nuevo));
    }

    @Override
    @Transactional
    public LibroResponseDTO actualizar(Long id, LibroRequestDTO dto) {
        LibroEntity existente = iLibroRepository.findById(id)
                .orElseThrow(() -> new LibroNoEncontradoException(id));
        validarIsbnDisponible(dto.getIsbn().trim(), id);
        LibroMapper.copiarDatos(dto, existente);
        return LibroMapper.toResponse(iLibroRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!iLibroRepository.existsById(id)) {
            throw new LibroNoEncontradoException(id);
        }
        iLibroRepository.deleteById(id);
    }

    @Override
    @Transactional
    public LibroResponseDTO reservar(Long id, ReservaRequestDTO dto) {
        LibroEntity libro = iLibroRepository.findById(id)
                .orElseThrow(() -> new LibroNoEncontradoException(id));

        // la cantidad tiene que venir y ser mayor que cero
        if (dto == null || dto.getCantidad() == null || dto.getCantidad() <= 0) {
            throw new CantidadInvalidaException();
        }

        // si no hay nada en stock se devuelve 409
        if (libro.getStock() == null || libro.getStock() <= 0) {
            throw new SinStockException(id);
        }

        // si piden mas de lo que hay se devuelve 422
        if (dto.getCantidad() > libro.getStock()) {
            throw new StockInsuficienteException(dto.getCantidad(), libro.getStock());
        }

        // se descuenta del stock y se guarda
        libro.setStock(libro.getStock() - dto.getCantidad());
        return LibroMapper.toResponse(iLibroRepository.save(libro));
    }

    private void validarIsbnDisponible(String isbn, Long idActual) {
        boolean duplicado;
        if (idActual == null) {
            duplicado = iLibroRepository.existsByIsbn(isbn);
        } else {
            duplicado = iLibroRepository.existsByIsbnAndIdNot(isbn, idActual);
        }
        if (duplicado) {
            throw new IsbnDuplicadoException(isbn);
        }
    }
}
