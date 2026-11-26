package com.faculdade.sensor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ContextoTest {

    @Test
    void contextoVazioNaoDeveTerVariaveis() {
        assertFalse(Contexto.vazio().contem("temperatura"));
    }

    @Test
    void comDeveDefinirOValor() {
        Contexto c = Contexto.vazio().com("temperatura", 85.5);
        assertTrue(c.contem("temperatura"));
        assertEquals(85.5, c.valor("temperatura"));
    }

    @Test
    void comDeveDevolverUmContextoNovoSemAlterarOOriginal() {
        Contexto base = Contexto.vazio().com("temperatura", 85);
        Contexto maior = base.com("pressao", 500);
        assertFalse(base.contem("pressao"));
        assertTrue(maior.contem("pressao"));
        assertTrue(maior.contem("temperatura"));
        assertFalse(Contexto.vazio().contem("temperatura"));
    }

    @Test
    void comDeveSubstituirUmValorExistenteSemAlterarOOriginal() {
        Contexto antes = Contexto.vazio().com("temperatura", 10);
        Contexto depois = antes.com("temperatura", 20);
        assertEquals(10, antes.valor("temperatura"));
        assertEquals(20, depois.valor("temperatura"));
    }

    @Test
    void variavelSemValorDeveSerRecusadaComONomeNaMensagem() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Contexto.vazio().valor("vibracao"));
        assertTrue(e.getMessage().contains("vibracao"));
    }

    @Test
    void nomeInvalidoDeveSerRecusado() {
        assertThrows(NullPointerException.class, () -> Contexto.vazio().com(null, 1));
        assertThrows(IllegalArgumentException.class, () -> Contexto.vazio().com("  ", 1));
    }

    @Test
    void valorNaoFinitoDeveSerRecusado() {
        assertThrows(IllegalArgumentException.class, () -> Contexto.vazio().com("x", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> Contexto.vazio().com("x", Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> Contexto.vazio().com("x", Double.NEGATIVE_INFINITY));
    }

    @Test
    void valorNegativoEZeroDevemSerAceitos() {
        Contexto c = Contexto.vazio().com("a", -5).com("b", 0);
        assertEquals(-5, c.valor("a"));
        assertEquals(0, c.valor("b"));
    }
}
