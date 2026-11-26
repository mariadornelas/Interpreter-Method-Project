package com.faculdade.sensor;

public enum Operador {
    MAIOR(">"),
    MAIOR_IGUAL(">="),
    MENOR("<"),
    MENOR_IGUAL("<="),
    IGUAL("=="),
    DIFERENTE("!=");

    private final String simbolo;

    Operador(String simbolo) {
        this.simbolo = simbolo;
    }

    public String simbolo() {
        return simbolo;
    }

    public boolean aplicar(double esquerda, double direita) {
        return switch (this) {
            case MAIOR -> esquerda > direita;
            case MAIOR_IGUAL -> esquerda >= direita;
            case MENOR -> esquerda < direita;
            case MENOR_IGUAL -> esquerda <= direita;
            case IGUAL -> esquerda == direita;
            case DIFERENTE -> esquerda != direita;
        };
    }

    public static Operador de(String simbolo) {
        for (Operador o : values()) {
            if (o.simbolo.equals(simbolo)) {
                return o;
            }
        }
        throw new IllegalArgumentException("operador desconhecido: " + simbolo);
    }
}
