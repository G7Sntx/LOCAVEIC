package com.locaveic.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.AprovarCobrancaRequest;
import com.locaveic.dto.CobrancaResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.StatusCobranca;
import com.locaveic.model.Usuario;
import com.locaveic.security.AuthInterceptor;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.CobrancaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Avaliação de avarias: gestor e administrador. */
@RestController
@RequestMapping("/api/cobrancas")
@RequiredArgsConstructor
@RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
public class CobrancaController {

    private final CobrancaService cobrancaService;

    @GetMapping
    public List<CobrancaResponse> listar(@RequestParam(required = false) StatusCobranca status,
                                         @RequestParam(name = "contrato_id", required = false) Long contratoId) {
        return cobrancaService.listar(status, contratoId);
    }

    @PostMapping("/{id}/aprovar")
    public CobrancaResponse aprovar(@PathVariable Long id, @Valid @RequestBody AprovarCobrancaRequest request,
                                    @RequestAttribute(AuthInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        return cobrancaService.aprovar(id, request.valor(), usuario);
    }
}
