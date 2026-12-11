package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record CobrancaResponse(
        Long id,
        Long contratoId,
        Long vistoriaId,
        String clienteNome,
        String veiculoPlaca,
        TipoDivergencia tipoDivergencia,
        BigDecimal valor,
        LocalDateTime dataGeracao,
        StatusCobranca status,
        Long usuarioAprovacaoId,
        String usuarioAprovacaoNome,
        LocalDateTime dataAprovacao) {
}
