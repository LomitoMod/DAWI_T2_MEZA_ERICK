package com.cibertec.dawit2.exceptions;

public class IsbnDuplicadoException extends RuntimeException {

    private final String isbn;

    public IsbnDuplicadoException(String isbn) {
        super("El ISBN '" + isbn + "' ya está registrado en otro libro");
        this.isbn = isbn;
    }

    public String getIsbn() {
        return isbn;
    }
}
