package com.faculdade.sensor;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MotorRegrasTest {

    private MotorRegras motor;

    @BeforeEach
    void preparar() {
        motor = new MotorRegras();
        motor.adicionar("superaquecimento", Nivel.CRITICO, "temperatura >= 90");
        motor.adicionar("sobrecarga", Nivel.ALERTA, "temperatura > 80 E (pressao >= 500 OU vibracao > 7)");
        motor.adicionar("pressao fora da faixa", Nivel.ALERTA, "pressao < 450 OU pressao > 550");
    }

    private static Contexto situacao(double temperatura, double pressao, double vibracao) {
        return Contexto.vazio().com("temperatura", temperatura).com("pressao", pressao).com("vibracao", vibracao);
    }

    private static List<String> nomes(List<Regra> regras) {
        return regras.stream().map(Regra::nome).toList();
    }

    // ---------------------------------------------------------------- cadastro

    @Test
    void deveCadastrarRegrasAPartirDoTexto() {
        assertEquals(3, motor.total());
        assertEquals(List.of("superaquecimento", "sobrecarga", "pressao fora da faixa"), motor.nomes());
    }

    @Test
    void nomeDuplicadoDeveSerRecusadoSemAlterarOMotor() {
        assertThrows(IllegalArgumentException.class,
                () -> motor.adicionar("sobrecarga", Nivel.CRITICO, "temperatura > 1"));
        assertEquals(3, motor.total());
        assertEquals(Nivel.ALERTA, motor.disparadas(situacao(85, 520, 0)).get(0).nivel());
    }

    @Test
    void textoInvalidoNaoDeveCadastrarNada() {
        RegraInvalidaException e = assertThrows(RegraInvalidaException.class,
                () -> motor.adicionar("quebrada", Nivel.ALERTA, "temperatura > E 80"));
        assertEquals(15, e.coluna());
        assertEquals(3, motor.total());
        assertFalse(motor.nomes().contains("quebrada"));
    }

    @Test
    void argumentosInvalidosNaoDevemCadastrarNada() {
        assertThrows(IllegalArgumentException.class, () -> motor.adicionar(" ", Nivel.ALERTA, "x > 1"));
        assertThrows(NullPointerException.class, () -> motor.adicionar(null, Nivel.ALERTA, "x > 1"));
        assertThrows(NullPointerException.class, () -> motor.adicionar("n1", null, "x > 1"));
        assertThrows(NullPointerException.class, () -> motor.adicionar("n2", Nivel.ALERTA, null));
        assertEquals(3, motor.total());
    }

    @Test
    void listaDeNomesDeveSerSomenteLeitura() {
        assertThrows(UnsupportedOperationException.class, () -> motor.nomes().add("x"));
    }

    // ---------------------------------------------------------------- interpretação

    @Test
    void nenhumaRegraDeveDispararEmSituacaoCalma() {
        assertTrue(motor.disparadas(situacao(55, 500, 1)).isEmpty());
    }

    @Test
    void deveDispararSoAsRegrasVerdadeirasNaOrdemDeCadastro() {
        assertEquals(List.of("sobrecarga"), nomes(motor.disparadas(situacao(85, 520, 2))));
        assertEquals(List.of("superaquecimento", "sobrecarga", "pressao fora da faixa"),
                nomes(motor.disparadas(situacao(92, 300, 9))));
    }

    @Test
    void curtoCircuitoDeveEvitarErroDeVariavelAusenteNaRegraQueNaoPrecisaDela() {
        MotorRegras m = new MotorRegras();
        m.adicionar("so temperatura", Nivel.ALERTA, "temperatura > 80 E vibracao > 1");
        // temperatura 50: a esquerda é falsa, então "vibracao" nem é lida
        assertTrue(m.disparadas(Contexto.vazio().com("temperatura", 50)).isEmpty());
    }

    @Test
    void variavelAusenteNecessariaDevePropagarOErroSemListaParcial() {
        Contexto semVibracao = Contexto.vazio().com("temperatura", 85).com("pressao", 100);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> motor.disparadas(semVibracao));
        assertTrue(e.getMessage().contains("vibracao"));
    }

    @Test
    void contextoNuloDeveSerRecusado() {
        assertThrows(NullPointerException.class, () -> motor.disparadas(null));
        assertThrows(NullPointerException.class, () -> motor.nivelGeral(null));
        assertThrows(NullPointerException.class, () -> new MotorRegras().disparadas(null));   // falha rápido, mesmo sem regras
    }

    @Test
    void mesmaRegraDeveServirParaContextosDiferentes() {
        assertEquals(1, motor.disparadas(situacao(85, 520, 0)).size());
        assertEquals(0, motor.disparadas(situacao(50, 500, 0)).size());
        assertEquals(1, motor.disparadas(situacao(85, 520, 0)).size());
    }

    @Test
    void listaDevolvidaNaoDeveAlterarOMotor() {
        List<Regra> lista = motor.disparadas(situacao(92, 300, 9));
        lista.clear();
        assertEquals(3, motor.disparadas(situacao(92, 300, 9)).size());
        assertEquals(3, motor.total());
    }

    // ---------------------------------------------------------------- nível geral

    @Test
    void nivelGeralSemRegrasDisparadasDeveSerNormal() {
        assertEquals(Nivel.NORMAL, motor.nivelGeral(situacao(55, 500, 1)));
    }

    @Test
    void nivelGeralDeveSerOMaiorEntreAsRegrasDisparadas() {
        assertEquals(Nivel.ALERTA, motor.nivelGeral(situacao(85, 520, 2)));
        assertEquals(Nivel.CRITICO, motor.nivelGeral(situacao(92, 300, 9)));
    }

    @Test
    void nivelGeralNaoDeveDependerDaOrdemDeCadastro() {
        MotorRegras invertido = new MotorRegras();
        invertido.adicionar("alerta", Nivel.ALERTA, "temperatura > 80");
        invertido.adicionar("critico", Nivel.CRITICO, "temperatura >= 90");
        MotorRegras direto = new MotorRegras();
        direto.adicionar("critico", Nivel.CRITICO, "temperatura >= 90");
        direto.adicionar("alerta", Nivel.ALERTA, "temperatura > 80");
        Contexto c = Contexto.vazio().com("temperatura", 95);
        assertEquals(Nivel.CRITICO, invertido.nivelGeral(c));
        assertEquals(Nivel.CRITICO, direto.nivelGeral(c));
    }

    @Test
    void regraDeNivelNormalDisparadaNaoDeveSubirONivel() {
        MotorRegras m = new MotorRegras();
        m.adicionar("calmo", Nivel.NORMAL, "temperatura < 60");
        assertEquals(Nivel.NORMAL, m.nivelGeral(Contexto.vazio().com("temperatura", 20)));
    }

    // ---------------------------------------------------------------- Regra

    @Test
    void regraDeveValidarOsArgumentos() {
        Expressao cond = new Comparacao("x", Operador.MAIOR, 1);
        assertThrows(NullPointerException.class, () -> new Regra(null, Nivel.ALERTA, cond));
        assertThrows(IllegalArgumentException.class, () -> new Regra(" ", Nivel.ALERTA, cond));
        assertThrows(NullPointerException.class, () -> new Regra("r", null, cond));
        assertThrows(NullPointerException.class, () -> new Regra("r", Nivel.ALERTA, null));
    }
}
