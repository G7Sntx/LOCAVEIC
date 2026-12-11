package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.ClienteRequest;
import com.locaveic.dto.ClienteResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Consulta liberada a todos os perfis; o cadastro é do atendente (Clientes e Condutores.RF-01 a RF-03). */
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(required = false) String busca) {
        return clienteService.listar(busca);
    }

    @GetMapping("/{id}")
    public ClienteResponse obter(@PathVariable Long id) {
        return clienteService.obter(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public ClienteResponse criar(@Valid @RequestBody ClienteRequest request) {
        return clienteService.criar(request);
    }

    @PutMapping("/{id}")
    @RequerPerfil(PerfilUsuario.ATENDENTE)
    public ClienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return clienteService.atualizar(id, request);
    }
}
