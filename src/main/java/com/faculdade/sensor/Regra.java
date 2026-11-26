package com.faculdade.sensor;

import java.util.Objects;


public record Regra(String nome, Nivel nivel, Expressao condicao) {

    public Regra {
        Objects.requireNonNull(nome, "nome não pode ser nulo");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("nome não pode ser vazio");
        }
        Objects.requireNonNull(nivel, "nível não pode ser nulo");
        Objects.requireNonNull(condicao, "condição não pode ser nula");
    }
}
