package com.faculdade.sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MotorRegras {

    private final List<Regra> regras = new ArrayList<>();

    public void adicionar(String nome, Nivel nivel, String texto) {
        Regra nova = new Regra(nome, nivel, AnalisadorRegras.analisar(texto));
        for (Regra existente : regras) {
            if (existente.nome().equals(nome)) {
                throw new IllegalArgumentException("já existe uma regra com o nome: " + nome);
            }
        }
        regras.add(nova);
    }

    public List<Regra> disparadas(Contexto contexto) {
        Objects.requireNonNull(contexto, "contexto não pode ser nulo");
        List<Regra> resultado = new ArrayList<>();
        for (Regra r : regras) {
            if (r.condicao().interpretar(contexto)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public Nivel nivelGeral(Contexto contexto) {
        Nivel pior = Nivel.NORMAL;
        for (Regra r : disparadas(contexto)) {
            if (r.nivel().compareTo(pior) > 0) {
                pior = r.nivel();
            }
        }
        return pior;
    }

    public int total() {
        return regras.size();
    }

    public List<String> nomes() {
        return regras.stream().map(Regra::nome).toList();
    }
}
