package com.locaveic.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.PainelResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.PainelService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/painel")
@RequiredArgsConstructor
@RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
public class PainelController {

    private final PainelService painelService;

    @GetMapping
    public PainelResponse consolidar(
            @RequestParam(name = "filial_id", required = false) Long filialId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return painelService.consolidar(filialId, inicio, fim);
    }
}
