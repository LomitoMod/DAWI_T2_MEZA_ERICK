package com.cibertec.dawit2.exceptions;

public class CantidadInvalidaException extends RuntimeException {

    public CantidadInvalidaException() {
        super("La cantidad solicitada debe ser mayor que cero");
    }
}
