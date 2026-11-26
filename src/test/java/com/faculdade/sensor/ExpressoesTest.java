package com.faculdade.sensor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ExpressoesTest {

    private static final Contexto CTX = Contexto.vazio().com("temperatura", 85).com("pressao", 400);

    private static Expressao verdadeira() {
        return new ExpressaoEspia(true);
    }

    private static Expressao falsa() {
        return new ExpressaoEspia(false);
    }

    // ---------------------------------------------------------------- terminal

    @Nested
    class ComparacaoTest {
        @Test
        void deveInterpretarContraOContexto() {
            assertTrue(new Comparacao("temperatura", Operador.MAIOR, 80).interpretar(CTX));
            assertFalse(new Comparacao("temperatura", Operador.MAIOR, 90).interpretar(CTX));
            assertTrue(new Comparacao("pressao", Operador.MENOR_IGUAL, 400).interpretar(CTX));
        }

        @Test
        void deveUsarOOperadorInformado() {
            assertTrue(new Comparacao("temperatura", Operador.IGUAL, 85).interpretar(CTX));
            assertFalse(new Comparacao("temperatura", Operador.DIFERENTE, 85).interpretar(CTX));
        }

        @Test
        void variavelAusenteDeveSerRecusada() {
            Comparacao c = new Comparacao("vibracao", Operador.MAIOR, 1);
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> c.interpretar(CTX));
            assertTrue(e.getMessage().contains("vibracao"));
        }

        @Test
        void toStringDeveUsarFormaQueOAnalisadorEntende() {
            assertEquals("temperatura > 80", new Comparacao("temperatura", Operador.MAIOR, 80).toString());
            assertEquals("x >= 0.5", new Comparacao("x", Operador.MAIOR_IGUAL, 0.5).toString());
            assertEquals("x < -3", new Comparacao("x", Operador.MENOR, -3).toString());
            assertEquals("x != 0", new Comparacao("x", Operador.DIFERENTE, 0.0).toString());
        }

        @Test
        void toStringNaoDeveUsarNotacaoCientifica() {
            assertEquals("x == 10000000000", new Comparacao("x", Operador.IGUAL, 1e10).toString());
            assertEquals("x == 0.00001", new Comparacao("x", Operador.IGUAL, 1e-5).toString());
        }

        @Test
        void argumentosInvalidosDevemSerRecusados() {
            assertThrows(NullPointerException.class, () -> new Comparacao(null, Operador.MAIOR, 1));
            assertThrows(IllegalArgumentException.class, () -> new Comparacao(" ", Operador.MAIOR, 1));
            assertThrows(NullPointerException.class, () -> new Comparacao("x", null, 1));
            assertThrows(IllegalArgumentException.class, () -> new Comparacao("x", Operador.MAIOR, Double.NaN));
            assertThrows(IllegalArgumentException.class,
                    () -> new Comparacao("x", Operador.MAIOR, Double.POSITIVE_INFINITY));
        }

        @Test
        void comparacoesIguaisDevemSerIguais() {
            assertEquals(new Comparacao("x", Operador.MAIOR, 1), new Comparacao("x", Operador.MAIOR, 1));
            assertNotEquals(new Comparacao("x", Operador.MAIOR, 1), new Comparacao("x", Operador.MENOR, 1));
        }
    }

    // ---------------------------------------------------------------- nonterminals

    @Nested
    class ExpressaoETest {
        @Test
        void tabelaVerdade() {
            assertTrue(new ExpressaoE(verdadeira(), verdadeira()).interpretar(CTX));
            assertFalse(new ExpressaoE(verdadeira(), falsa()).interpretar(CTX));
            assertFalse(new ExpressaoE(falsa(), verdadeira()).interpretar(CTX));
            assertFalse(new ExpressaoE(falsa(), falsa()).interpretar(CTX));
        }

        @Test
        void naoDeveInterpretarADireitaSeAEsquerdaForFalsa() {
            ExpressaoEspia esquerda = new ExpressaoEspia(false);
            ExpressaoEspia direita = new ExpressaoEspia(true);
            new ExpressaoE(esquerda, direita).interpretar(CTX);
            assertEquals(1, esquerda.chamadas());
            assertEquals(0, direita.chamadas());
        }

        @Test
        void deveInterpretarADireitaSeAEsquerdaForVerdadeira() {
            ExpressaoEspia esquerda = new ExpressaoEspia(true);
            ExpressaoEspia direita = new ExpressaoEspia(true);
            new ExpressaoE(esquerda, direita).interpretar(CTX);
            assertEquals(1, esquerda.chamadas());
            assertEquals(1, direita.chamadas());
        }

        @Test
        void curtoCircuitoDeveEvitarErroDeVariavelAusente() {
            Expressao e = new ExpressaoE(new Comparacao("temperatura", Operador.MAIOR, 100),
                    new Comparacao("vibracao", Operador.MAIOR, 1));
            assertFalse(e.interpretar(CTX));       // a esquerda é falsa: "vibracao" nem é lida
        }

        @Test
        void variavelAusenteDaDireitaDeveSerRecusadaQuandoPrecisaSerLida() {
            Expressao e = new ExpressaoE(new Comparacao("temperatura", Operador.MAIOR, 50),
                    new Comparacao("vibracao", Operador.MAIOR, 1));
            assertThrows(IllegalArgumentException.class, () -> e.interpretar(CTX));
        }

        @Test
        void toStringDeveFicarEntreParenteses() {
            assertEquals("(temperatura > 80 E pressao < 500)", new ExpressaoE(
                    new Comparacao("temperatura", Operador.MAIOR, 80),
                    new Comparacao("pressao", Operador.MENOR, 500)).toString());
        }

        @Test
        void argumentosNulosDevemSerRecusados() {
            assertThrows(NullPointerException.class, () -> new ExpressaoE(null, verdadeira()));
            assertThrows(NullPointerException.class, () -> new ExpressaoE(verdadeira(), null));
        }
    }

    @Nested
    class ExpressaoOuTest {
        @Test
        void tabelaVerdade() {
            assertTrue(new ExpressaoOu(verdadeira(), verdadeira()).interpretar(CTX));
            assertTrue(new ExpressaoOu(verdadeira(), falsa()).interpretar(CTX));
            assertTrue(new ExpressaoOu(falsa(), verdadeira()).interpretar(CTX));
            assertFalse(new ExpressaoOu(falsa(), falsa()).interpretar(CTX));
        }

        @Test
        void naoDeveInterpretarADireitaSeAEsquerdaForVerdadeira() {
            ExpressaoEspia esquerda = new ExpressaoEspia(true);
            ExpressaoEspia direita = new ExpressaoEspia(true);
            new ExpressaoOu(esquerda, direita).interpretar(CTX);
            assertEquals(1, esquerda.chamadas());
            assertEquals(0, direita.chamadas());
        }

        @Test
        void deveInterpretarADireitaSeAEsquerdaForFalsa() {
            ExpressaoEspia esquerda = new ExpressaoEspia(false);
            ExpressaoEspia direita = new ExpressaoEspia(false);
            new ExpressaoOu(esquerda, direita).interpretar(CTX);
            assertEquals(1, esquerda.chamadas());
            assertEquals(1, direita.chamadas());
        }

        @Test
        void curtoCircuitoDeveEvitarErroDeVariavelAusente() {
            Expressao e = new ExpressaoOu(new Comparacao("temperatura", Operador.MAIOR, 50),
                    new Comparacao("vibracao", Operador.MAIOR, 1));
            assertTrue(e.interpretar(CTX));        // a esquerda é verdadeira: "vibracao" nem é lida
        }

        @Test
        void variavelAusenteDaDireitaDeveSerRecusadaQuandoPrecisaSerLida() {
            Expressao e = new ExpressaoOu(new Comparacao("temperatura", Operador.MAIOR, 100),
                    new Comparacao("vibracao", Operador.MAIOR, 1));
            assertThrows(IllegalArgumentException.class, () -> e.interpretar(CTX));
        }

        @Test
        void toStringDeveFicarEntreParenteses() {
            assertEquals("(temperatura > 80 OU pressao < 500)", new ExpressaoOu(
                    new Comparacao("temperatura", Operador.MAIOR, 80),
                    new Comparacao("pressao", Operador.MENOR, 500)).toString());
        }

        @Test
        void argumentosNulosDevemSerRecusados() {
            assertThrows(NullPointerException.class, () -> new ExpressaoOu(null, verdadeira()));
            assertThrows(NullPointerException.class, () -> new ExpressaoOu(verdadeira(), null));
        }
    }

    @Nested
    class ExpressaoNaoTest {
        @Test
        void deveInverterOResultado() {
            assertFalse(new ExpressaoNao(verdadeira()).interpretar(CTX));
            assertTrue(new ExpressaoNao(falsa()).interpretar(CTX));
        }

        @Test
        void negacaoDuplaDeveVoltarAoOriginal() {
            assertTrue(new ExpressaoNao(new ExpressaoNao(verdadeira())).interpretar(CTX));
        }

        @Test
        void deveInterpretarAExpressaoInternaUmaVez() {
            ExpressaoEspia interna = new ExpressaoEspia(true);
            new ExpressaoNao(interna).interpretar(CTX);
            assertEquals(1, interna.chamadas());
        }

        @Test
        void toStringDeveColocarNaoNaFrente() {
            assertEquals("NAO vibracao > 3", new ExpressaoNao(new Comparacao("vibracao", Operador.MAIOR, 3)).toString());
            assertEquals("NAO (a > 1 E b > 2)", new ExpressaoNao(new ExpressaoE(
                    new Comparacao("a", Operador.MAIOR, 1), new Comparacao("b", Operador.MAIOR, 2))).toString());
        }

        @Test
        void argumentoNuloDeveSerRecusado() {
            assertThrows(NullPointerException.class, () -> new ExpressaoNao(null));
        }
    }

    @Test
    void arvoreComposta() {
        // temperatura > 80 E (pressao >= 500 OU NAO pressao > 300)
        Expressao arvore = new ExpressaoE(
                new Comparacao("temperatura", Operador.MAIOR, 80),
                new ExpressaoOu(
                        new Comparacao("pressao", Operador.MAIOR_IGUAL, 500),
                        new ExpressaoNao(new Comparacao("pressao", Operador.MAIOR, 300))));
        assertFalse(arvore.interpretar(CTX));                                   // pressao 400
        assertTrue(arvore.interpretar(CTX.com("pressao", 520)));
        assertTrue(arvore.interpretar(CTX.com("pressao", 250)));
        assertFalse(arvore.interpretar(CTX.com("temperatura", 70).com("pressao", 520)));
    }
}
