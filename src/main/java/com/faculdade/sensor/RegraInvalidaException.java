package com.faculdade.sensor;

public class RegraInvalidaException extends RuntimeException {

    private final int coluna;

    public RegraInvalidaException(String mensagem, int coluna) {
        super(mensagem + " (coluna " + coluna + ")");
        this.coluna = coluna;
    }

    public int coluna() {
        return coluna;
    }
}
