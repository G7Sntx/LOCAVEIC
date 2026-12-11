package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record PainelResponse(
        Long filialId,
        LocalDate inicio,
        LocalDate fim,
        long totalVeiculos,
        long veiculosDisponiveis,
        long veiculosAlugados,
        long veiculosEmManutencao,
        BigDecimal taxaOcupacao,
        BigDecimal faturamento) {
}
