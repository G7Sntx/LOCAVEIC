package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record PagamentoResponse(
        Long id,
        Long contratoId,
        BigDecimal valor,
        StatusPagamento status,
        LocalDateTime dataPagamento,
        Long usuarioConfirmacaoId,
        String usuarioConfirmacaoNome) {
}
