package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record VistoriaResponse(
        Long id,
        Long contratoId,
        TipoVistoria tipo,
        LocalDateTime dataHora,
        int quilometragem,
        NivelCombustivel nivelCombustivel,
        String observacoesAvarias,
        Long filialDevolucaoEfetivaId,
        String filialDevolucaoEfetivaNome,
        List<String> fotos) {
}
