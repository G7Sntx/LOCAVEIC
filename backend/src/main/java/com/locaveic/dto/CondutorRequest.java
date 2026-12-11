package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record CondutorRequest(
        @NotNull Long clienteId,
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 5) String categoriaCnh,
        @NotBlank @Size(max = 20) String numeroRegistroCnh,
        @NotNull LocalDate dataValidadeCnh,
        @NotNull LocalDate dataPrimeiraHabilitacao,
        @NotNull LocalDate dataNascimento) {
}
