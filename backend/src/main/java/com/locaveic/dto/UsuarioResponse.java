package com.locaveic.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.locaveic.model.*;

import jakarta.validation.constraints.*;

public record UsuarioResponse(
        Long id,
        String nome,
        String login,
        PerfilUsuario perfil,
        Long filialId,
        String filialNome,
        boolean ativo) {
}
