package com.locaveic.regra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.locaveic.model.NivelCombustivel;
import com.locaveic.model.TipoDivergencia;
import com.locaveic.service.regra.ComparadorVistorias;
import com.locaveic.service.regra.ComparadorVistorias.DadosVistoria;
import com.locaveic.service.regra.ComparadorVistorias.Divergencia;
import com.locaveic.service.regra.ComparadorVistorias.Parametros;

class ComparadorVistoriasTest {

    private static final Parametros PARAMETROS = new Parametros(200, new BigDecimal("1.50"), new BigDecimal("40.00"));

    private DadosVistoria v(int km, NivelCombustivel nivel, String obs) {
        return new DadosVistoria(km, nivel, obs);
    }

    @Test
    void devolucaoIgualARetiradaNaoGeraDivergencia() {
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, ""), v(10150, NivelCombustivel.CHEIO, null), 1, PARAMETROS);
        assertTrue(r.isEmpty());
    }

    @Test
    void quilometragemAcimaDaFranquiaGeraCobrancaAutomatica() {
        // 2 diárias = 400 km de franquia; 500 km rodados = 100 km excedentes x 1,50
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, ""), v(10500, NivelCombustivel.CHEIO, ""), 2, PARAMETROS);
        assertEquals(1, r.size());
        assertEquals(TipoDivergencia.KM_EXCEDENTE, r.get(0).tipo());
        assertEquals(new BigDecimal("150.00"), r.get(0).valor());
    }

    @Test
    void combustivelAbaixoDoNivelDaRetiradaGeraCobranca() {
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, ""), v(10100, NivelCombustivel.MEIO, ""), 1, PARAMETROS);
        assertEquals(1, r.size());
        assertEquals(TipoDivergencia.COMBUSTIVEL, r.get(0).tipo());
        assertEquals(new BigDecimal("80.00"), r.get(0).valor());
    }

    @Test
    void avariaNovaNaoTemValorAutomatico() {
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, "Risco leve no para-choque"),
                v(10100, NivelCombustivel.CHEIO, "Risco leve no para-choque; amassado na porta"), 1, PARAMETROS);
        assertEquals(1, r.size());
        assertEquals(TipoDivergencia.AVARIA, r.get(0).tipo());
        assertNull(r.get(0).valor());
    }

    @Test
    void mesmaObservacaoDaRetiradaNaoEAvaria() {
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, "Risco leve  no para-choque"),
                v(10100, NivelCombustivel.CHEIO, "risco leve no para-choque "), 1, PARAMETROS);
        assertTrue(r.isEmpty());
    }

    @Test
    void divergenciaSemParametroNaoGeraValor() {
        Parametros semValores = new Parametros(200, BigDecimal.ZERO, BigDecimal.ZERO);
        List<Divergencia> r = ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, ""), v(10600, NivelCombustivel.VAZIO, ""), 1, semValores);
        assertEquals(2, r.size());
        assertNull(r.get(0).valor());
        assertNull(r.get(1).valor());
    }

    @Test
    void quilometragemMenorQueADaRetiradaEInvalida() {
        assertThrows(IllegalArgumentException.class, () -> ComparadorVistorias.comparar(
                v(10000, NivelCombustivel.CHEIO, ""), v(9999, NivelCombustivel.CHEIO, ""), 1, PARAMETROS));
    }
}
