package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.PagamentoRequest;
import com.locaveic.dto.PagamentoResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.StatusPagamento;
import com.locaveic.model.Usuario;
import com.locaveic.security.AuthInterceptor;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.PagamentoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @GetMapping
    public List<PagamentoResponse> listar(@RequestParam(name = "contrato_id", required = false) Long contratoId,
                                          @RequestParam(required = false) StatusPagamento status) {
        return pagamentoService.listar(contratoId, status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @RequerPerfil({PerfilUsuario.ATENDENTE, PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public PagamentoResponse registrar(@Valid @RequestBody PagamentoRequest request) {
        return pagamentoService.registrar(request);
    }

    @PostMapping("/{id}/confirmar")
    @RequerPerfil({PerfilUsuario.GESTOR, PerfilUsuario.ADMINISTRADOR})
    public PagamentoResponse confirmar(@PathVariable Long id,
                                       @RequestAttribute(AuthInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        return pagamentoService.confirmar(id, usuario);
    }
}
