package com.faculdade.sensor;

import java.math.BigDecimal;
import java.util.Objects;

public record Comparacao(String variavel, Operador operador, double valor) implements Expressao {

    public Comparacao {
        Objects.requireNonNull(variavel, "variável não pode ser nula");
        if (variavel.isBlank()) {
            throw new IllegalArgumentException("variável não pode ser vazia");
        }
        Objects.requireNonNull(operador, "operador não pode ser nulo");
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException("o valor deve ser finito: " + valor);
        }
    }

    @Override
    public boolean interpretar(Contexto contexto) {
        return operador.aplicar(contexto.valor(variavel), valor);
    }

    @Override
    public String toString() {
        String numero = new BigDecimal(String.valueOf(valor)).stripTrailingZeros().toPlainString();
        return variavel + " " + operador.simbolo() + " " + numero;
    }
}
