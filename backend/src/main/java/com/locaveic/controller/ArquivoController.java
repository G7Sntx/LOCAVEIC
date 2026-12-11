package com.locaveic.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.locaveic.dto.ArquivoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.ArquivoService;

import lombok.RequiredArgsConstructor;

/** Upload e leitura das fotos de vistoria. A leitura exige autenticação (dados pessoais podem aparecer nas fotos). */
@RestController
@RequestMapping("/api/arquivos")
@RequiredArgsConstructor
public class ArquivoController {

    private final ArquivoService arquivoService;

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil({PerfilUsuario.ATENDENTE, PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public ArquivoResponse enviar(@RequestParam("arquivo") MultipartFile arquivo) {
        return arquivoService.salvar(arquivo);
    }

    @GetMapping("/{nome}")
    public ResponseEntity<Resource> obter(@PathVariable String nome) {
        Resource recurso = arquivoService.carregar(nome);
        return ResponseEntity.ok()
                .contentType(arquivoService.tipoDe(nome))
                .cacheControl(CacheControl.noStore())
                .body(recurso);
    }
}
