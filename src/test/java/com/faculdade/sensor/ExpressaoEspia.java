package com.faculdade.sensor;

/** Expressão falsa, de resultado fixo, que conta quantas vezes foi interpretada. */
class ExpressaoEspia implements Expressao {

    private final boolean resultado;
    private int chamadas = 0;

    ExpressaoEspia(boolean resultado) {
        this.resultado = resultado;
    }

    @Override
    public boolean interpretar(Contexto contexto) {
        chamadas++;
        return resultado;
    }

    int chamadas() {
        return chamadas;
    }
}
