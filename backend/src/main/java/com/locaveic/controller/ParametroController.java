package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.ParametroRequest;
import com.locaveic.dto.ParametroResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.ParametroService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
public class ParametroController {

    private final ParametroService parametroService;

    @GetMapping
    public List<ParametroResponse> listar() {
        return parametroService.listar();
    }

    /** Cria uma nova versão ativa para a categoria; a anterior vira histórico. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public ParametroResponse criar(@Valid @RequestBody ParametroRequest request) {
        return parametroService.criarNovaVersao(request);
    }
}
