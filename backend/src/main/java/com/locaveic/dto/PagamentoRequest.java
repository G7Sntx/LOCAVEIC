package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record PagamentoRequest(
        @NotNull Long contratoId,
        @NotNull @DecimalMin("0.01") BigDecimal valor) {
}
