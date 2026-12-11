package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

/** Dados de uma vistoria. Na devolução, a filial efetiva é obrigatória. */
public record VistoriaRequest(
        @NotNull Long contratoId,
        @NotNull TipoVistoria tipo,
        @NotNull @Min(0) Integer quilometragem,
        @NotNull NivelCombustivel nivelCombustivel,
        @Size(max = 2000) String observacoesAvarias,
        Long filialDevolucaoEfetivaId,
        @NotNull @Size(min = 1, max = 10, message = "informe de 1 a 10 fotos") List<String> fotos) {
}
