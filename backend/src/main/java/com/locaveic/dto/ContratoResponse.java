package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record ContratoResponse(
        Long id,
        Long orcamentoId,
        Long clienteId,
        String clienteNome,
        Long condutorId,
        String condutorNome,
        Long veiculoId,
        String veiculoPlaca,
        String veiculoModelo,
        String categoriaVeiculo,
        Long filialRetiradaId,
        String filialRetiradaNome,
        Long filialDevolucaoId,
        String filialDevolucaoNome,
        LocalDate periodoInicio,
        LocalDate periodoFim,
        LocalDateTime dataRetirada,
        LocalDateTime dataDevolucaoPrevista,
        BigDecimal valorTotal,
        StatusContrato status,
        boolean exigeSeguroCaucao) {
}
