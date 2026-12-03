package com.cibertec.dawit2.exceptions;

public class SinStockException extends RuntimeException {

    public SinStockException(Long id) {
        super("No existe stock disponible para el libro con id " + id);
    }
}
