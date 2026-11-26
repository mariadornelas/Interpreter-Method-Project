package com.faculdade.sensor;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Testes de projeto: garantem que a estrutura do Interpreter foi respeitada. */
class InterpreterDesignTest {

    private static final List<Class<?>> NAO_TERMINAIS =
            List.of(ExpressaoE.class, ExpressaoOu.class, ExpressaoNao.class);

    @Test
    void interfaceExpressaoDeveTerSoOMetodoInterpretar() {
        Method[] metodos = Expressao.class.getDeclaredMethods();
        assertEquals(1, metodos.length);
        assertEquals("interpretar", metodos[0].getName());
    }

    @Test
    void todasAsExpressoesDevemImplementarAInterface() {
        for (Class<?> c : List.of(Comparacao.class, ExpressaoE.class, ExpressaoOu.class, ExpressaoNao.class)) {
            assertTrue(Expressao.class.isAssignableFrom(c), c.getSimpleName());
        }
    }

    @Test
    void naoTerminaisDevemSoConhecerAInterfaceExpressao() {
        for (Class<?> c : NAO_TERMINAIS) {
            for (RecordComponent rc : c.getRecordComponents()) {
                assertEquals(Expressao.class, rc.getType(), c.getSimpleName() + "." + rc.getName());
            }
        }
    }

    @Test
    void terminalNaoDeveTerOutrasExpressoesDentro() {
        for (RecordComponent rc : Comparacao.class.getRecordComponents()) {
            assertFalse(Expressao.class.isAssignableFrom(rc.getType()), rc.getName());
        }
    }

    @Test
    void arvoreNaoDeveConhecerOAnalisadorNemOMotor() {
        for (Class<?> c : List.of(Comparacao.class, ExpressaoE.class, ExpressaoOu.class, ExpressaoNao.class,
                Expressao.class, Contexto.class)) {
            for (var campo : c.getDeclaredFields()) {
                assertNotEquals(AnalisadorRegras.class, campo.getType());
                assertNotEquals(MotorRegras.class, campo.getType());
            }
            for (Method m : c.getDeclaredMethods()) {
                assertFalse(Arrays.asList(m.getParameterTypes()).contains(AnalisadorRegras.class));
                assertFalse(Arrays.asList(m.getParameterTypes()).contains(MotorRegras.class));
            }
        }
    }

    @Test
    void analisadorNaoDeveSerInstanciavel() {
        for (Constructor<?> c : AnalisadorRegras.class.getDeclaredConstructors()) {
            assertTrue(Modifier.isPrivate(c.getModifiers()));
        }
    }

    @Test
    void novaExpressaoDeveFuncionarNaArvoreSemMudarNadaDoQueExiste() {
        // uma expressão inventada só aqui: "o sensor está em manutenção"
        Expressao emManutencao = ctx -> ctx.contem("manutencao");
        Expressao regra = new ExpressaoE(
                new ExpressaoNao(emManutencao),
                new Comparacao("temperatura", Operador.MAIOR, 80));

        Contexto normal = Contexto.vazio().com("temperatura", 90);
        assertTrue(regra.interpretar(normal));
        assertFalse(regra.interpretar(normal.com("manutencao", 1)));
    }

    @Test
    void mesmaArvoreDeveSerReutilizadaEmContextosDiferentes() {
        Expressao regra = AnalisadorRegras.analisar("temperatura > 80");
        assertTrue(regra.interpretar(Contexto.vazio().com("temperatura", 90)));
        assertFalse(regra.interpretar(Contexto.vazio().com("temperatura", 70)));
        assertTrue(regra.interpretar(Contexto.vazio().com("temperatura", 81)));
    }

    @Test
    void interpretarNaoDeveAlterarAArvore() {
        Expressao regra = AnalisadorRegras.analisar("temperatura > 80 E (pressao >= 500 OU NAO vibracao < 7)");
        String antes = regra.toString();
        Expressao copia = AnalisadorRegras.analisar(antes);
        regra.interpretar(Contexto.vazio().com("temperatura", 90).com("pressao", 600).com("vibracao", 1));
        assertEquals(antes, regra.toString());
        assertEquals(copia, regra);
    }
}
