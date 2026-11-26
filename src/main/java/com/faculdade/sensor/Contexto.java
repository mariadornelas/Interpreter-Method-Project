package com.faculdade.sensor;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class Contexto {

    private static final Contexto VAZIO = new Contexto(Map.of());

    private final Map<String, Double> valores;

    private Contexto(Map<String, Double> valores) {
        this.valores = valores;
    }

    public static Contexto vazio() {
        return VAZIO;
    }

    public Contexto com(String nome, double valor) {
        Objects.requireNonNull(nome, "nome não pode ser nulo");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("nome não pode ser vazio");
        }
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException("o valor de '" + nome + "' deve ser finito: " + valor);
        }
        Map<String, Double> novo = new TreeMap<>(valores);
        novo.put(nome, valor);
        return new Contexto(Map.copyOf(novo));
    }

    public boolean contem(String nome) {
        return valores.containsKey(nome);
    }

    public double valor(String nome) {
        Double v = valores.get(nome);
        if (v == null) {
            throw new IllegalArgumentException("variável sem valor no contexto: " + nome);
        }
        return v;
    }
}
