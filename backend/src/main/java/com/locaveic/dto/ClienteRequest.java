package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record ClienteRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 20) String documento,
        @NotBlank @Size(max = 20) String telefone,
        @Email @Size(max = 150) String email) {
}
