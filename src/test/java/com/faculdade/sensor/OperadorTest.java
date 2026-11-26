package com.faculdade.sensor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OperadorTest {

    @Test
    void maiorDeveSerEstrito() {
        assertTrue(Operador.MAIOR.aplicar(2, 1));
        assertFalse(Operador.MAIOR.aplicar(1, 1));
        assertFalse(Operador.MAIOR.aplicar(0, 1));
    }

    @Test
    void maiorOuIgualDeveIncluirOLimite() {
        assertTrue(Operador.MAIOR_IGUAL.aplicar(2, 1));
        assertTrue(Operador.MAIOR_IGUAL.aplicar(1, 1));
        assertFalse(Operador.MAIOR_IGUAL.aplicar(0, 1));
    }

    @Test
    void menorDeveSerEstrito() {
        assertTrue(Operador.MENOR.aplicar(0, 1));
        assertFalse(Operador.MENOR.aplicar(1, 1));
        assertFalse(Operador.MENOR.aplicar(2, 1));
    }

    @Test
    void menorOuIgualDeveIncluirOLimite() {
        assertTrue(Operador.MENOR_IGUAL.aplicar(0, 1));
        assertTrue(Operador.MENOR_IGUAL.aplicar(1, 1));
        assertFalse(Operador.MENOR_IGUAL.aplicar(2, 1));
    }

    @Test
    void igualDeveCompararExatamente() {
        assertTrue(Operador.IGUAL.aplicar(1, 1));
        assertFalse(Operador.IGUAL.aplicar(1, 2));
        assertFalse(Operador.IGUAL.aplicar(2, 1));
    }

    @Test
    void diferenteDeveSerOContrarioDeIgual() {
        assertFalse(Operador.DIFERENTE.aplicar(1, 1));
        assertTrue(Operador.DIFERENTE.aplicar(1, 2));
        assertTrue(Operador.DIFERENTE.aplicar(2, 1));
    }

    @Test
    void simbolosDevemSerOsDaLinguagem() {
        assertEquals(">", Operador.MAIOR.simbolo());
        assertEquals(">=", Operador.MAIOR_IGUAL.simbolo());
        assertEquals("<", Operador.MENOR.simbolo());
        assertEquals("<=", Operador.MENOR_IGUAL.simbolo());
        assertEquals("==", Operador.IGUAL.simbolo());
        assertEquals("!=", Operador.DIFERENTE.simbolo());
    }

    @Test
    void deveEncontrarOperadorPeloSimbolo() {
        for (Operador o : Operador.values()) {
            assertSame(o, Operador.de(o.simbolo()));
        }
    }

    @Test
    void simboloDesconhecidoDeveSerRecusado() {
        assertThrows(IllegalArgumentException.class, () -> Operador.de("=>"));
        assertThrows(IllegalArgumentException.class, () -> Operador.de("="));
        assertThrows(IllegalArgumentException.class, () -> Operador.de(null));
    }
}
