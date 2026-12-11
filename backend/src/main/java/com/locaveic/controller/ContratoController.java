package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.ContratoRequest;
import com.locaveic.dto.ContratoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.StatusContrato;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.ContratoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/contratos")
@RequiredArgsConstructor
public class ContratoController {

    private final ContratoService contratoService;

    @GetMapping
    public List<ContratoResponse> listar(@RequestParam(required = false) StatusContrato status,
                                         @RequestParam(name = "cliente_id", required = false) Long clienteId) {
        return contratoService.listar(status, clienteId);
    }

    @GetMapping("/{id}")
    public ContratoResponse obter(@PathVariable Long id) {
        return contratoService.obter(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public ContratoResponse criar(@Valid @RequestBody ContratoRequest request) {
        return contratoService.criar(request);
    }

    @PostMapping("/{id}/cancelar")
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public ContratoResponse cancelar(@PathVariable Long id) {
        return contratoService.cancelar(id);
    }
}
