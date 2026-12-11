package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.AtivoRequest;
import com.locaveic.dto.TarifaRequest;
import com.locaveic.dto.TarifaResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.TarifaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tarifas")
@RequiredArgsConstructor
public class TarifaController {

    private final TarifaService tarifaService;

    @GetMapping
    public List<TarifaResponse> listar() {
        return tarifaService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public TarifaResponse criar(@Valid @RequestBody TarifaRequest request) {
        return tarifaService.criar(request);
    }

    @PutMapping("/{id}")
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public TarifaResponse atualizar(@PathVariable Long id, @Valid @RequestBody TarifaRequest request) {
        return tarifaService.atualizar(id, request);
    }

    @PatchMapping("/{id}/ativo")
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public TarifaResponse definirAtivo(@PathVariable Long id, @Valid @RequestBody AtivoRequest request) {
        return tarifaService.definirAtivo(id, request.ativo());
    }
}
