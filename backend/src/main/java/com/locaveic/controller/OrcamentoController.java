package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.OrcamentoRequest;
import com.locaveic.dto.OrcamentoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.StatusOrcamento;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.OrcamentoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orcamentos")
@RequiredArgsConstructor
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    @GetMapping
    public List<OrcamentoResponse> listar(@RequestParam(required = false) StatusOrcamento status,
                                          @RequestParam(name = "condutor_id", required = false) Long condutorId) {
        return orcamentoService.listar(status, condutorId);
    }

    @GetMapping("/{id}")
    public OrcamentoResponse obter(@PathVariable Long id) {
        return orcamentoService.obter(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public OrcamentoResponse criar(@Valid @RequestBody OrcamentoRequest request) {
        return orcamentoService.criar(request);
    }

    @PostMapping("/{id}/aprovar")
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public OrcamentoResponse aprovar(@PathVariable Long id) {
        return orcamentoService.aprovar(id);
    }

    @PostMapping("/{id}/reprovar")
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public OrcamentoResponse reprovar(@PathVariable Long id) {
        return orcamentoService.reprovar(id);
    }
}
