package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record TarifaResponse(
        Long id,
        String categoriaVeiculo,
        BigDecimal valorDiaria,
        LocalDateTime vigenciaInicio,
        LocalDateTime vigenciaFim,
        boolean ativo) {
}
