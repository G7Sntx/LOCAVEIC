package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.CondutorRequest;
import com.locaveic.dto.CondutorResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/condutores")
@RequiredArgsConstructor
public class CondutorController {

    private final ClienteService clienteService;

    @GetMapping
    public List<CondutorResponse> listar(@RequestParam(name = "cliente_id", required = false) Long clienteId) {
        return clienteService.listarCondutores(clienteId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public CondutorResponse criar(@Valid @RequestBody CondutorRequest request) {
        return clienteService.criarCondutor(request);
    }

    @PutMapping("/{id}")
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public CondutorResponse atualizar(@PathVariable Long id, @Valid @RequestBody CondutorRequest request) {
        return clienteService.atualizarCondutor(id, request);
    }
}
