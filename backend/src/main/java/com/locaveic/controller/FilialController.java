package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.AtivoRequest;
import com.locaveic.dto.FilialRequest;
import com.locaveic.dto.FilialResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.FilialService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/filiais")
@RequiredArgsConstructor
public class FilialController {

    private final FilialService filialService;

    @GetMapping
    public List<FilialResponse> listar(@RequestParam(name = "apenas_ativas", defaultValue = "false") boolean apenasAtivas) {
        return filialService.listar(apenasAtivas);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil(PerfilUsuario.ADMINISTRADOR)
    public FilialResponse criar(@Valid @RequestBody FilialRequest request) {
        return filialService.criar(request);
    }

    @PutMapping("/{id}")
    @RequerPerfil(PerfilUsuario.ADMINISTRADOR)
    public FilialResponse atualizar(@PathVariable Long id, @Valid @RequestBody FilialRequest request) {
        return filialService.atualizar(id, request);
    }

    @PatchMapping("/{id}/ativo")
    @RequerPerfil(PerfilUsuario.ADMINISTRADOR)
    public FilialResponse definirAtivo(@PathVariable Long id, @Valid @RequestBody AtivoRequest request) {
        return filialService.definirAtivo(id, request.ativo());
    }
}
