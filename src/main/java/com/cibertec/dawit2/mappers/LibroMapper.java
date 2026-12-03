package com.cibertec.dawit2.mappers;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.entity.LibroEntity;

public final class LibroMapper {

    private LibroMapper() {
    }

    public static LibroEntity toEntity(LibroRequestDTO dto) {
        return LibroEntity.builder()
                .titulo(dto.getTitulo().trim())
                .autor(dto.getAutor().trim())
                .isbn(dto.getIsbn().trim())
                .stock(dto.getStock())
                .build();
    }

    public static void copiarDatos(LibroRequestDTO dto, LibroEntity entity) {
        entity.setTitulo(dto.getTitulo().trim());
        entity.setAutor(dto.getAutor().trim());
        entity.setIsbn(dto.getIsbn().trim());
        entity.setStock(dto.getStock());
    }

    public static LibroResponseDTO toResponse(LibroEntity entity) {
        return LibroResponseDTO.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .autor(entity.getAutor())
                .isbn(entity.getIsbn())
                .stock(entity.getStock())
                .build();
    }

    public static LibroRequestDTO toRequest(LibroResponseDTO response) {
        return LibroRequestDTO.builder()
                .titulo(response.getTitulo())
                .autor(response.getAutor())
                .isbn(response.getIsbn())
                .stock(response.getStock())
                .build();
    }
}
