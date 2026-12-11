package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record FinanceiroContratoResponse(
        Long contratoId,
        Long clienteId,
        String clienteNome,
        String veiculoPlaca,
        StatusContrato statusContrato,
        BigDecimal valorContrato,
        List<CobrancaResponse> cobrancas,
        BigDecimal totalCobrancas,
        List<PagamentoResponse> pagamentos,
        BigDecimal totalConfirmado,
        BigDecimal totalPendente,
        BigDecimal saldo) {
}
