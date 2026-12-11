package com.locaveic.service.regra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Cálculo do valor estimado: quantidade de diárias x valor da diária aplicada (RN-07). */
public final class CalculoOrcamento {

    private CalculoOrcamento() {
    }

    /**
     * Diferença em dias entre o fim e o início, com mínimo de 1 diária (datas iguais contam 1).
     *
     * @throws IllegalArgumentException se o fim for anterior ao início
     */
    public static long quantidadeDiarias(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("O período final não pode ser anterior ao inicial.");
        }
        return Math.max(1, ChronoUnit.DAYS.between(inicio, fim));
    }

    public static BigDecimal valorEstimado(long diarias, BigDecimal valorDiaria) {
        return valorDiaria.multiply(BigDecimal.valueOf(diarias)).setScale(2, RoundingMode.HALF_UP);
    }
}
