package com.cibertec.dawit2.exceptions;

public class StockInsuficienteException extends RuntimeException {

    private final int solicitada;
    private final int disponible;

    public StockInsuficienteException(int solicitada, int disponible) {
        super("Stock insuficiente para la reserva: se pidieron " + solicitada
                + " pero solo hay " + disponible + " disponibles");
        this.solicitada = solicitada;
        this.disponible = disponible;
    }

    public int getSolicitada() {
        return solicitada;
    }

    public int getDisponible() {
        return disponible;
    }
}
