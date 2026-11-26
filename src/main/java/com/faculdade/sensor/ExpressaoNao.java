package com.faculdade.sensor;

import java.util.Objects;

public record ExpressaoNao(Expressao interna) implements Expressao {

    public ExpressaoNao {
        Objects.requireNonNull(interna, "expressão não pode ser nula");
    }

    @Override
    public boolean interpretar(Contexto contexto) {
        return !interna.interpretar(contexto);
    }

    @Override
    public String toString() {
        return "NAO " + interna;
    }
}
