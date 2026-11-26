package com.faculdade.sensor;

import java.util.Objects;

public record ExpressaoE(Expressao esquerda, Expressao direita) implements Expressao {

    public ExpressaoE {
        Objects.requireNonNull(esquerda, "esquerda não pode ser nula");
        Objects.requireNonNull(direita, "direita não pode ser nula");
    }

    @Override
    public boolean interpretar(Contexto contexto) {
        return esquerda.interpretar(contexto) && direita.interpretar(contexto);
    }

    @Override
    public String toString() {
        return "(" + esquerda + " E " + direita + ")";
    }
}
