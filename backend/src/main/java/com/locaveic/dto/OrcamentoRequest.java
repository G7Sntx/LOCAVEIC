package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record OrcamentoRequest(
        @NotNull Long condutorId,
        @NotBlank @Size(max = 30) String categoriaVeiculo,
        @NotNull LocalDate periodoInicio,
        @NotNull LocalDate periodoFim,
        @NotNull Long filialRetiradaId,
        @NotNull Long filialDevolucaoId,
        @Size(max = 2000) String historicoDeclarado) {
}
