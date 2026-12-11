package com.locaveic.regra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.locaveic.service.regra.CalculoOrcamento;

class CalculoOrcamentoTest {

    @Test
    void datasIguaisContamUmaDiaria() {
        LocalDate dia = LocalDate.of(2026, 12, 10);
        assertEquals(1, CalculoOrcamento.quantidadeDiarias(dia, dia));
    }

    @Test
    void quantidadeEADiferencaEmDias() {
        assertEquals(1, CalculoOrcamento.quantidadeDiarias(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11)));
        assertEquals(5, CalculoOrcamento.quantidadeDiarias(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 15)));
    }

    @Test
    void periodoFinalAnteriorAoInicialEInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> CalculoOrcamento.quantidadeDiarias(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9)));
    }

    @Test
    void valorEstimadoEDiariasVezesValorDaDiaria() {
        assertEquals(new BigDecimal("600.00"), CalculoOrcamento.valorEstimado(5, new BigDecimal("120.00")));
        assertEquals(new BigDecimal("259.98"), CalculoOrcamento.valorEstimado(2, new BigDecimal("129.99")));
    }
}
