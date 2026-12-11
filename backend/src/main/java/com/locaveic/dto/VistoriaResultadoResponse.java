package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

/** Resultado do registro de uma vistoria: divergências, cobranças geradas e novo estado do veículo e do contrato. */
public record VistoriaResultadoResponse(
        VistoriaResponse vistoria,
        List<DivergenciaResponse> divergencias,
        List<CobrancaResponse> cobrancas,
        StatusDisponibilidade statusVeiculo,
        StatusContrato statusContrato) {
}
