package com.cibertec.dawit2.exceptions;

public class LibroNoEncontradoException extends RuntimeException {

    private final Long id;

    public LibroNoEncontradoException(Long id) {
        super("Libro no encontrado con id " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
