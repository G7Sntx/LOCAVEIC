package com.locaveic.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.VeiculoRequest;
import com.locaveic.dto.VeiculoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.StatusDisponibilidade;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.VeiculoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/veiculos")
@RequiredArgsConstructor
public class VeiculoController {

    private final VeiculoService veiculoService;

    @GetMapping
    public List<VeiculoResponse> listar(@RequestParam(name = "filial_id", required = false) Long filialId,
                                        @RequestParam(required = false) StatusDisponibilidade status,
                                        @RequestParam(required = false) String categoria) {
        return veiculoService.listar(filialId, status, categoria);
    }

    @GetMapping("/disponiveis")
    public List<VeiculoResponse> disponiveis(@RequestParam String categoria,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
                                             @RequestParam(name = "filial_id", required = false) Long filialId) {
        return veiculoService.disponiveis(categoria, inicio, fim, filialId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil({PerfilUsuario.ADMINISTRADOR, PerfilUsuario.ATENDENTE})
    public VeiculoResponse criar(@Valid @RequestBody VeiculoRequest request) {
        return veiculoService.criar(request);
    }

    @PutMapping("/{id}")
    @RequerPerfil(PerfilUsuario.ADMINISTRADOR)
    public VeiculoResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoRequest request) {
        return veiculoService.atualizar(id, request);
    }

    @PostMapping("/{id}/concluir-manutencao")
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public VeiculoResponse concluirManutencao(@PathVariable Long id) {
        return veiculoService.concluirManutencao(id);
    }
}
