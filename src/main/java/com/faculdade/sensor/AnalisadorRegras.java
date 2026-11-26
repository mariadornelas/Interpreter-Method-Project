package com.faculdade.sensor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class AnalisadorRegras {

    static final int PROFUNDIDADE_MAXIMA = 50;

    private static final Set<String> RESERVADAS = Set.of("E", "OU", "NAO");

    private AnalisadorRegras() { }

    public static Expressao analisar(String texto) {
        Objects.requireNonNull(texto, "texto não pode ser nulo");
        if (texto.isBlank()) {
            throw new RegraInvalidaException("a regra está vazia", 1);
        }
        Parser parser = new Parser(tokenizar(texto));
        Expressao raiz = parser.regra(0);
        parser.exigirFim();
        return raiz;
    }

    private enum Tipo { NUMERO, IDENTIFICADOR, OPERADOR, ABRE, FECHA, FIM }

    private record Token(Tipo tipo, String texto, int coluna) { }

    private static List<Token> tokenizar(String s) {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            int coluna = i + 1;
            if (Character.isWhitespace(c)) {
                i++;
            } else if (c == '(') {
                tokens.add(new Token(Tipo.ABRE, "(", coluna));
                i++;
            } else if (c == ')') {
                tokens.add(new Token(Tipo.FECHA, ")", coluna));
                i++;
            } else if (c == '>' || c == '<') {
                boolean comIgual = i + 1 < s.length() && s.charAt(i + 1) == '=';
                tokens.add(new Token(Tipo.OPERADOR, comIgual ? c + "=" : String.valueOf(c), coluna));
                i += comIgual ? 2 : 1;
            } else if (c == '=' || c == '!') {
                if (i + 1 < s.length() && s.charAt(i + 1) == '=') {
                    tokens.add(new Token(Tipo.OPERADOR, c + "=", coluna));
                    i += 2;
                } else {
                    throw new RegraInvalidaException(
                            c == '=' ? "use '==' para comparar igualdade" : "use '!=' para diferença", coluna);
                }
            } else if (Character.isDigit(c) || (c == '-' && i + 1 < s.length() && Character.isDigit(s.charAt(i + 1)))) {
                int inicio = i;
                i++;
                while (i < s.length() && Character.isDigit(s.charAt(i))) {
                    i++;
                }
                if (i < s.length() && s.charAt(i) == '.') {
                    i++;
                    int depoisDoPonto = i;
                    while (i < s.length() && Character.isDigit(s.charAt(i))) {
                        i++;
                    }
                    if (i == depoisDoPonto) {
                        throw new RegraInvalidaException("número incompleto depois do ponto", coluna);
                    }
                }
                tokens.add(new Token(Tipo.NUMERO, s.substring(inicio, i), coluna));
            } else if (Character.isLetter(c) || c == '_') {
                int inicio = i;
                while (i < s.length() && (Character.isLetterOrDigit(s.charAt(i)) || s.charAt(i) == '_')) {
                    i++;
                }
                tokens.add(new Token(Tipo.IDENTIFICADOR, s.substring(inicio, i), coluna));
            } else {
                throw new RegraInvalidaException("caractere inesperado '" + c + "'", coluna);
            }
        }
        tokens.add(new Token(Tipo.FIM, "", s.length() + 1));
        return tokens;
    }

    private static final class Parser {
        private final List<Token> tokens;
        private int posicao = 0;

        private Parser(List<Token> tokens) {
            this.tokens = tokens;
        }

        private Token atual() {
            return tokens.get(posicao);
        }

        private boolean ehPalavra(String palavra) {
            Token t = atual();
            return t.tipo() == Tipo.IDENTIFICADOR && t.texto().equals(palavra);
        }

        Expressao regra(int profundidade) {
            Expressao e = termo(profundidade);
            while (ehPalavra("OU")) {
                posicao++;
                e = new ExpressaoOu(e, termo(profundidade));
            }
            return e;
        }

        private Expressao termo(int profundidade) {
            Expressao e = fator(profundidade);
            while (ehPalavra("E")) {
                posicao++;
                e = new ExpressaoE(e, fator(profundidade));
            }
            return e;
        }

        private Expressao fator(int profundidade) {
            if (profundidade > PROFUNDIDADE_MAXIMA) {
                throw new RegraInvalidaException(
                        "regra aninhada demais (máximo de " + PROFUNDIDADE_MAXIMA + " níveis)", atual().coluna());
            }
            if (ehPalavra("NAO")) {
                posicao++;
                return new ExpressaoNao(fator(profundidade + 1));
            }
            if (atual().tipo() == Tipo.ABRE) {
                posicao++;
                Expressao dentro = regra(profundidade + 1);
                if (atual().tipo() != Tipo.FECHA) {
                    throw erro("esperado ')'");
                }
                posicao++;
                return dentro;
            }
            return comparacao();
        }

        private Expressao comparacao() {
            Token variavel = atual();
            if (variavel.tipo() != Tipo.IDENTIFICADOR) {
                throw erro("esperado o nome de uma variável");
            }
            if (RESERVADAS.contains(variavel.texto())) {
                throw erro("'" + variavel.texto() + "' é palavra reservada e não pode ser variável");
            }
            posicao++;

            Token operador = atual();
            if (operador.tipo() != Tipo.OPERADOR) {
                throw erro("esperado um operador (>, >=, <, <=, == ou !=)");
            }
            posicao++;

            Token numero = atual();
            if (numero.tipo() != Tipo.NUMERO) {
                throw erro("esperado um número");
            }
            posicao++;

            double valor = Double.parseDouble(numero.texto());
            if (!Double.isFinite(valor)) {
                throw new RegraInvalidaException("número grande demais: " + numero.texto(), numero.coluna());
            }
            return new Comparacao(variavel.texto(), Operador.de(operador.texto()), valor);
        }

        void exigirFim() {
            if (atual().tipo() != Tipo.FIM) {
                throw erro("esperado E, OU ou o fim da regra");
            }
        }

        private RegraInvalidaException erro(String esperado) {
            Token t = atual();
            String achado = t.tipo() == Tipo.FIM ? "o fim da regra" : "'" + t.texto() + "'";
            return new RegraInvalidaException(esperado + ", mas veio " + achado, t.coluna());
        }
    }
}
