package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record VeiculoRequest(
        @NotNull Long filialId,
        @NotBlank @Size(max = 8) String placa,
        @NotBlank @Size(max = 100) String modelo,
        @NotBlank @Size(max = 30) String categoria) {
}
