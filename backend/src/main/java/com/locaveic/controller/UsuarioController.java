package com.locaveic.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.AtivoRequest;
import com.locaveic.dto.UsuarioRequest;
import com.locaveic.dto.UsuarioResponse;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.Usuario;
import com.locaveic.security.AuthInterceptor;
import com.locaveic.security.RequerPerfil;
import com.locaveic.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Gerenciamento de usuários e perfis: exclusivo do administrador (Autenticação e Perfis.RF-03). */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@RequerPerfil(PerfilUsuario.ADMINISTRADOR)
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.criar(request);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.atualizar(id, request);
    }

    @PatchMapping("/{id}/ativo")
    public UsuarioResponse definirAtivo(@PathVariable Long id, @Valid @RequestBody AtivoRequest request,
                                        @RequestAttribute(AuthInterceptor.ATRIBUTO_USUARIO) Usuario logado) {
        return usuarioService.definirAtivo(id, request.ativo(), logado);
    }
}
