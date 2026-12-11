package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.VistoriaRequest;
import com.locaveic.dto.VistoriaResponse;
import com.locaveic.dto.VistoriaResultadoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.VistoriaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Não há PUT nem DELETE: vistorias salvas são imutáveis (RN-05). */
@RestController
@RequestMapping("/api/vistorias")
@RequiredArgsConstructor
public class VistoriaController {

    private final VistoriaService vistoriaService;

    @GetMapping
    public List<VistoriaResponse> listar(@RequestParam(name = "contrato_id") Long contratoId) {
        return vistoriaService.listarPorContrato(contratoId);
    }

    @GetMapping("/{id}")
    public VistoriaResponse obter(@PathVariable Long id) {
        return vistoriaService.obter(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public VistoriaResultadoResponse registrar(@Valid @RequestBody VistoriaRequest request) {
        return vistoriaService.registrar(request);
    }
}
