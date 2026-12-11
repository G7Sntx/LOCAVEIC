package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record UsuarioRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 50) String login,
        @Size(max = 72) String senha,
        @NotNull PerfilUsuario perfil,
        Long filialId) {
}
