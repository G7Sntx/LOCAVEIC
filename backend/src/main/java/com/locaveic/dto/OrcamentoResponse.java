package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

/** Orçamento com o resultado da elegibilidade e, quando reprovado, os motivos. */
public record OrcamentoResponse(
        Long id,
        Long condutorId,
        String condutorNome,
        Long clienteId,
        String clienteNome,
        Long filialRetiradaId,
        String filialRetiradaNome,
        Long filialDevolucaoId,
        String filialDevolucaoNome,
        String categoriaVeiculo,
        LocalDate periodoInicio,
        LocalDate periodoFim,
        long quantidadeDiarias,
        BigDecimal valorDiariaAplicada,
        BigDecimal valorEstimado,
        ResultadoElegibilidade resultadoElegibilidade,
        List<String> motivosReprovacao,
        boolean exigeSeguroCaucao,
        StatusOrcamento status,
        String historicoDeclarado,
        LocalDateTime dataEmissao,
        LocalDateTime dataValidade,
        Long contratoId) {
}
