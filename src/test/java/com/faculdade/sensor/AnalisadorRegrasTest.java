package com.faculdade.sensor;

import static com.faculdade.sensor.Operador.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AnalisadorRegrasTest {

    private static Expressao analisar(String texto) {
        return AnalisadorRegras.analisar(texto);
    }

    private static Comparacao a() {
        return new Comparacao("a", MAIOR, 1);
    }

    private static Comparacao b() {
        return new Comparacao("b", MAIOR, 2);
    }

    private static Comparacao c() {
        return new Comparacao("c", MAIOR, 3);
    }

    private static RegraInvalidaException erro(String texto) {
        return assertThrows(RegraInvalidaException.class, () -> analisar(texto), "texto: " + texto);
    }

    // ---------------------------------------------------------------- o que deve ser aceito

    @Nested
    class Aceitos {
        @Test
        void comparacaoSimples() {
            assertEquals(new Comparacao("temperatura", MAIOR, 80), analisar("temperatura > 80"));
        }

        @Test
        void todosOsOperadores() {
            for (Operador op : Operador.values()) {
                assertEquals(new Comparacao("x", op, 1), analisar("x " + op.simbolo() + " 1"), op.name());
            }
        }

        @Test
        void operadoresSemEspacos() {
            assertEquals(new Comparacao("x", MAIOR_IGUAL, 1), analisar("x>=1"));
            assertEquals(new Comparacao("x", DIFERENTE, 1), analisar("x!=1"));
            assertEquals(new Comparacao("x", MENOR, 1), analisar("x<1"));
        }

        @Test
        void numerosDecimaisENegativos() {
            assertEquals(new Comparacao("x", MAIOR_IGUAL, -3.5), analisar("x >= -3.5"));
            assertEquals(new Comparacao("x", MAIOR, 0.25), analisar("x > 0.25"));
            assertEquals(new Comparacao("x", IGUAL, 10), analisar("x == 10"));
            assertEquals(new Comparacao("x", MENOR, -7), analisar("x < -7"));
        }

        @Test
        void nomesDeVariaveis() {
            assertEquals(new Comparacao("temp_1", MAIOR, 0), analisar("temp_1 > 0"));
            assertEquals(new Comparacao("t2", MAIOR, 0), analisar("t2 > 0"));
            assertEquals(new Comparacao("_x", MAIOR, 0), analisar("_x > 0"));
            assertEquals(new Comparacao("pressão", MAIOR, 1), analisar("pressão > 1"));
        }

        @Test
        void espacosTabulacoesEQuebrasDeLinhaNaoImportam() {
            assertEquals(new ExpressaoE(a(), b()), analisar("  a   >\t1\nE\n b>2 "));
        }

        @Test
        void eTemPrecedenciaSobreOu() {
            assertEquals(new ExpressaoOu(a(), new ExpressaoE(b(), c())), analisar("a > 1 OU b > 2 E c > 3"));
            assertEquals(new ExpressaoOu(new ExpressaoE(a(), b()), c()), analisar("a > 1 E b > 2 OU c > 3"));
        }

        @Test
        void parentesesMudamAPrecedencia() {
            assertEquals(new ExpressaoE(new ExpressaoOu(a(), b()), c()), analisar("(a > 1 OU b > 2) E c > 3"));
        }

        @Test
        void naoLigaMaisForteQueE() {
            assertEquals(new ExpressaoE(new ExpressaoNao(a()), b()), analisar("NAO a > 1 E b > 2"));
        }

        @Test
        void naoComParenteses() {
            assertEquals(new ExpressaoNao(new ExpressaoE(a(), b())), analisar("NAO (a > 1 E b > 2)"));
        }

        @Test
        void naoDuplo() {
            assertEquals(new ExpressaoNao(new ExpressaoNao(a())), analisar("NAO NAO a > 1"));
        }

        @Test
        void operadoresIguaisAssociamAEsquerda() {
            assertEquals(new ExpressaoOu(new ExpressaoOu(a(), b()), c()), analisar("a > 1 OU b > 2 OU c > 3"));
            assertEquals(new ExpressaoE(new ExpressaoE(a(), b()), c()), analisar("a > 1 E b > 2 E c > 3"));
        }

        @Test
        void parentesesRedundantes() {
            assertEquals(a(), analisar("((a > 1))"));
        }

        @Test
        void regraDoExemploDaGramatica() {
            Expressao esperada = new ExpressaoE(
                    new Comparacao("temperatura", MAIOR, 80),
                    new ExpressaoOu(
                            new Comparacao("pressao", MAIOR_IGUAL, 500),
                            new ExpressaoNao(new Comparacao("vibracao", MENOR, 7))));
            assertEquals(esperada, analisar("temperatura > 80 E (pressao >= 500 OU NAO vibracao < 7)"));
        }

        @Test
        void aRegraAnalisadaDeveSerInterpretavel() {
            Expressao regra = analisar("temperatura > 80 E (pressao >= 500 OU vibracao > 7)");
            Contexto ctx = Contexto.vazio().com("temperatura", 85).com("pressao", 520).com("vibracao", 1);
            assertTrue(regra.interpretar(ctx));
            assertFalse(regra.interpretar(ctx.com("pressao", 100)));
            assertTrue(regra.interpretar(ctx.com("pressao", 100).com("vibracao", 9)));
        }

        @Test
        void aProfundidadeMaximaDeveSerAceita() {
            String texto = "(".repeat(AnalisadorRegras.PROFUNDIDADE_MAXIMA) + "a > 1"
                    + ")".repeat(AnalisadorRegras.PROFUNDIDADE_MAXIMA);
            assertEquals(a(), analisar(texto));
            String nao = "NAO ".repeat(AnalisadorRegras.PROFUNDIDADE_MAXIMA) + "a > 1";
            assertDoesNotThrow(() -> analisar(nao));
        }
    }

    // ---------------------------------------------------------------- forma canônica

    @Nested
    class FormaCanonica {
        @Test
        void toStringDeveSerCanonico() {
            assertEquals("((temperatura > 80 E pressao >= 500) OU NAO vibracao < 7)",
                    analisar("temperatura>80 E pressao>=500 OU NAO vibracao<7").toString());
        }

        @Test
        void analisarOToStringDeveDarAMesmaArvore() {
            String[] textos = {
                    "a > 1",
                    "a > 1 E b > 2 OU c > 3",
                    "a > 1 E (b > 2 OU c > 3)",
                    "NAO (a > 1 E b > 2) OU NAO NAO c > 3",
                    "a > 1 OU (b > 2 OU c > 3)",
                    "x >= -3.5 E y != 0.00001",
                    "a > 1 E b > 2 E c > 3",
            };
            for (String t : textos) {
                Expressao original = analisar(t);
                assertEquals(original, analisar(original.toString()), t);
            }
        }
    }

    // ---------------------------------------------------------------- o que deve ser recusado

    @Nested
    class Recusados {
        @Test
        void textoNuloDeveSerRecusado() {
            assertThrows(NullPointerException.class, () -> analisar(null));
        }

        @Test
        void textoVazioOuEmBrancoDeveSerRecusado() {
            assertEquals(1, erro("").coluna());
            assertTrue(erro("   ").getMessage().contains("vazia"));
        }

        @Test
        void faltaONumero() {
            RegraInvalidaException e = erro("temperatura >");
            assertEquals(14, e.coluna());
            assertTrue(e.getMessage().contains("número"));
        }

        @Test
        void faltaOOperador() {
            RegraInvalidaException e = erro("temperatura 80");
            assertEquals(13, e.coluna());
            assertTrue(e.getMessage().contains("operador"));
        }

        @Test
        void faltaAVariavel() {
            RegraInvalidaException e = erro("> 80");
            assertEquals(1, e.coluna());
            assertTrue(e.getMessage().contains("variável"));
        }

        @Test
        void palavraReservadaNoLugarDoNumero() {
            RegraInvalidaException e = erro("temperatura > E");
            assertEquals(15, e.coluna());
            assertTrue(e.getMessage().contains("número"));
        }

        @Test
        void palavraReservadaNaoPodeSerVariavel() {
            RegraInvalidaException e = erro("E > 3");
            assertEquals(1, e.coluna());
            assertTrue(e.getMessage().contains("reservada"));
            assertTrue(erro("OU > 3").getMessage().contains("reservada"));
        }

        @Test
        void parentesesNaoFechado() {
            RegraInvalidaException e = erro("(a > 1");
            assertEquals(7, e.coluna());
            assertTrue(e.getMessage().contains("')'"));
        }

        @Test
        void parentesesSobrando() {
            RegraInvalidaException e = erro("a > 1)");
            assertEquals(6, e.coluna());
        }

        @Test
        void parentesesVazios() {
            assertEquals(2, erro("()").coluna());
        }

        @Test
        void duasComparacoesSemConector() {
            RegraInvalidaException e = erro("a > 1 b > 2");
            assertEquals(7, e.coluna());
            assertTrue(e.getMessage().contains("E, OU"));
        }

        @Test
        void conectorSemOperandoDaDireita() {
            RegraInvalidaException e = erro("a > 1 E");
            assertEquals(8, e.coluna());
            assertTrue(e.getMessage().contains("fim da regra"));
        }

        @Test
        void conectorSemOperandoDaEsquerda() {
            assertEquals(1, erro("E a > 1").coluna());
        }

        @Test
        void conectoresSeguidos() {
            RegraInvalidaException e = erro("a > 1 OU OU b > 2");
            assertEquals(10, e.coluna());
        }

        @Test
        void naoSemOperando() {
            assertEquals(4, erro("NAO").coluna());
        }

        @Test
        void palavrasReservadasEmMinusculasNaoValem() {
            assertEquals(7, erro("a > 1 e b > 2").coluna());
            assertEquals(7, erro("a > 1 ou b > 2").coluna());
            // "nao" minúsculo é um nome de variável válido; o erro aparece no "a", onde faltava o operador
            assertEquals(5, erro("nao a > 1").coluna());
        }

        @Test
        void igualSozinhoDeveSugerirIgualIgual() {
            RegraInvalidaException e = erro("a = 1");
            assertEquals(3, e.coluna());
            assertTrue(e.getMessage().contains("=="));
        }

        @Test
        void exclamacaoSozinhaDeveSugerirDiferente() {
            RegraInvalidaException e = erro("a ! 1");
            assertEquals(3, e.coluna());
            assertTrue(e.getMessage().contains("!="));
        }

        @Test
        void caractereInesperado() {
            RegraInvalidaException e = erro("a > 1 # 2");
            assertEquals(7, e.coluna());
            assertTrue(e.getMessage().contains("#"));
        }

        @Test
        void pontoSemDigitosDepois() {
            RegraInvalidaException e = erro("a > 1.");
            assertEquals(5, e.coluna());
            assertTrue(e.getMessage().contains("ponto"));
        }

        @Test
        void sinalDeMenosSemNumero() {
            RegraInvalidaException e = erro("a > -");
            assertEquals(5, e.coluna());
            assertTrue(e.getMessage().contains("'-'"));
        }

        @Test
        void doisPontosNoNumero() {
            assertEquals(8, erro("a > 1.2.3").coluna());
        }

        @Test
        void numeroGrandeDemais() {
            RegraInvalidaException e = erro("a > " + "9".repeat(400));
            assertEquals(5, e.coluna());
            assertTrue(e.getMessage().contains("grande demais"));
        }

        @Test
        void parentesesAninhadosDemais() {
            int n = AnalisadorRegras.PROFUNDIDADE_MAXIMA + 1;
            RegraInvalidaException e = erro("(".repeat(n) + "a > 1" + ")".repeat(n));
            assertTrue(e.getMessage().contains("aninhada demais"));
        }

        @Test
        void naoAninhadosDemais() {
            RegraInvalidaException e = erro("NAO ".repeat(AnalisadorRegras.PROFUNDIDADE_MAXIMA + 1) + "a > 1");
            assertTrue(e.getMessage().contains("aninhada demais"));
        }

        @Test
        void mensagemDeveTrazerAColuna() {
            RegraInvalidaException e = erro("a > ");
            assertTrue(e.getMessage().contains("coluna " + e.coluna()));
        }

        @Test
        void aMensagemDeveDizerOQueVeio() {
            assertTrue(erro("a > 1 b").getMessage().contains("'b'"));
            assertTrue(erro("a >").getMessage().contains("fim da regra"));
        }
    }
}
