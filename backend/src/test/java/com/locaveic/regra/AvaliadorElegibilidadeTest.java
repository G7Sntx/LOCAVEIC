package com.locaveic.regra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.locaveic.service.regra.AvaliadorElegibilidade;
import com.locaveic.service.regra.AvaliadorElegibilidade.DadosCondutor;
import com.locaveic.service.regra.AvaliadorElegibilidade.DadosParametro;
import com.locaveic.service.regra.AvaliadorElegibilidade.Resultado;

class AvaliadorElegibilidadeTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 8);
    private static final DadosParametro PARAMETRO = new DadosParametro("B", 21, 12);

    private DadosCondutor condutor(String cat, LocalDate validade, LocalDate primeira, LocalDate nasc) {
        return new DadosCondutor(cat, validade, primeira, nasc);
    }

    @Test
    void condutorQueAtendeATodosOsCriteriosEAprovado() {
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("B", LocalDate.of(2031, 1, 1), LocalDate.of(2015, 3, 10), LocalDate.of(1990, 5, 20)),
                PARAMETRO, HOJE);
        assertTrue(r.aprovado());
        assertTrue(r.motivos().isEmpty());
        assertEquals(36, r.idade());
        assertFalse(r.maiorRisco());
    }

    @Test
    void cnhVencidaReprova() {
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("B", LocalDate.of(2026, 12, 7), LocalDate.of(2015, 3, 10), LocalDate.of(1990, 5, 20)),
                PARAMETRO, HOJE);
        assertFalse(r.aprovado());
        assertEquals(1, r.motivos().size());
    }

    @Test
    void cnhQueVenceNoDiaDaAvaliacaoAindaEVigente() {
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("B", HOJE, LocalDate.of(2015, 3, 10), LocalDate.of(1990, 5, 20)), PARAMETRO, HOJE);
        assertTrue(r.aprovado());
    }

    @Test
    void categoriaIncompativelReprova() {
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("A", LocalDate.of(2031, 1, 1), LocalDate.of(2015, 3, 10), LocalDate.of(1990, 5, 20)),
                PARAMETRO, HOJE);
        assertFalse(r.aprovado());
    }

    @Test
    void idadeMinimaEhCalculadaNaDataDaAvaliacao() {
        // Faz 21 anos em 09/12/2026: um dia depois da avaliação
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("B", LocalDate.of(2031, 1, 1), LocalDate.of(2020, 1, 1), LocalDate.of(2005, 12, 9)),
                PARAMETRO, HOJE);
        assertEquals(20, r.idade());
        assertFalse(r.aprovado());
    }

    @Test
    void tempoMinimoDeHabilitacaoReprova() {
        Resultado r = AvaliadorElegibilidade.avaliar(
                condutor("B", LocalDate.of(2031, 1, 1), LocalDate.of(2026, 6, 1), LocalDate.of(1990, 5, 20)),
                PARAMETRO, HOJE);
        assertFalse(r.aprovado());
        assertEquals(6, r.mesesHabilitacao());
    }

    @Test
    void maiorRiscoValeAteCincoAnosInclusive() {
        DadosCondutor noLimite = condutor("B", LocalDate.of(2031, 1, 1), HOJE.minusYears(5), LocalDate.of(1990, 5, 20));
        DadosCondutor depoisDoLimite = condutor("B", LocalDate.of(2031, 1, 1), HOJE.minusYears(5).minusDays(1),
                LocalDate.of(1990, 5, 20));
        assertTrue(AvaliadorElegibilidade.avaliar(noLimite, PARAMETRO, HOJE).maiorRisco());
        assertFalse(AvaliadorElegibilidade.avaliar(depoisDoLimite, PARAMETRO, HOJE).maiorRisco());
    }
}
