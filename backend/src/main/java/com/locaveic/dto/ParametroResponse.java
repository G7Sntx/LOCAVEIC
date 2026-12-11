package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record ParametroResponse(
        Long id,
        String categoriaVeiculo,
        String categoriaCnhExigida,
        int idadeMinima,
        int tempoMinimoHabilitacaoMeses,
        boolean ativo,
        LocalDateTime dataAtualizacao) {
}
