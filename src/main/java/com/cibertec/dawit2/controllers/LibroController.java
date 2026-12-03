package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;
import com.cibertec.dawit2.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final ILibroService iLibroService;

    @GetMapping
    public ResponseEntity<List<LibroResponseDTO>> listar() {
        return ResponseEntity.ok(iLibroService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(iLibroService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<LibroResponseDTO> registrar(@Valid @RequestBody LibroRequestDTO dto) {
        LibroResponseDTO creado = iLibroService.registrar(dto);
        return ResponseEntity.status(201).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LibroRequestDTO dto) {
        return ResponseEntity.ok(iLibroService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        iLibroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponseDTO> reservar(
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequestDTO dto) {
        return ResponseEntity.ok(iLibroService.reservar(id, dto));
    }
}
