package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record ParametroRequest(
        @NotBlank @Size(max = 30) String categoriaVeiculo,
        @NotBlank @Size(max = 5) String categoriaCnhExigida,
        @NotNull @Min(0) Integer idadeMinima,
        @NotNull @Min(0) Integer tempoMinimoHabilitacaoMeses) {
}
