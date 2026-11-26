package com.faculdade.sensor;

public class App {

    public static void main(String[] args) {
        MotorRegras motor = new MotorRegras();
        motor.adicionar("superaquecimento", Nivel.CRITICO, "temperatura >= 90");
        motor.adicionar("sobrecarga", Nivel.ALERTA, "temperatura > 80 E (pressao >= 500 OU vibracao > 7)");
        motor.adicionar("pressao fora da faixa", Nivel.ALERTA, "pressao < 450 OU pressao > 550");
        motor.adicionar("tudo calmo", Nivel.NORMAL, "NAO (vibracao > 3) E temperatura < 60");

        System.out.println("== Árvore de uma regra ==");
        Expressao arvore = AnalisadorRegras.analisar("temperatura > 80 E pressao >= 500 OU vibracao > 7");
        System.out.println("E tem precedência sobre OU: " + arvore);

        Contexto[] situacoes = {
                Contexto.vazio().com("temperatura", 55).com("pressao", 500).com("vibracao", 1),
                Contexto.vazio().com("temperatura", 85).com("pressao", 520).com("vibracao", 2),
                Contexto.vazio().com("temperatura", 92).com("pressao", 300).com("vibracao", 9),
        };
        for (int i = 0; i < situacoes.length; i++) {
            System.out.println("\n== Situação " + (i + 1) + " ==");
            for (Regra r : motor.disparadas(situacoes[i])) {
                System.out.println("disparou: " + r.nome() + " (" + r.nivel() + ")");
            }
            System.out.println("nível geral: " + motor.nivelGeral(situacoes[i]));
        }

        System.out.println("\n== Regra inválida ==");
        try {
            motor.adicionar("quebrada", Nivel.ALERTA, "temperatura > E 80");
        } catch (RegraInvalidaException e) {
            System.out.println("recusada: " + e.getMessage());
        }
        System.out.println("regras cadastradas: " + motor.nomes());
    }
}
