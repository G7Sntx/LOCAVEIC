package com.locaveic.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locaveic.dto.LoginRequest;
import com.locaveic.dto.LoginResponse;
import com.locaveic.dto.UsuarioResponse;
import com.locaveic.model.Usuario;
import com.locaveic.security.AuthInterceptor;
import com.locaveic.service.AuthService;
import com.locaveic.service.Mapeador;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final Mapeador mapeador;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UsuarioResponse me(@RequestAttribute(AuthInterceptor.ATRIBUTO_USUARIO) Usuario usuario) {
        return mapeador.usuario(usuario);
    }
}
