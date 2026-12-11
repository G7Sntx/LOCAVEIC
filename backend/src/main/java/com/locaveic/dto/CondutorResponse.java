package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record CondutorResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        String nome,
        String categoriaCnh,
        String numeroRegistroCnh,
        LocalDate dataValidadeCnh,
        LocalDate dataPrimeiraHabilitacao,
        LocalDate dataNascimento) {
}
