package com.locaveic.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.LoginRequest;
import com.locaveic.dto.LoginResponse;
import com.locaveic.exception.NaoAutenticadoException;
import com.locaveic.model.Usuario;
import com.locaveic.repository.UsuarioRepository;
import com.locaveic.security.TokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String CREDENCIAIS_INVALIDAS = "Login ou senha inválidos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByLogin(request.login().trim().toLowerCase())
                .orElseThrow(() -> new NaoAutenticadoException(CREDENCIAIS_INVALIDAS));
        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new NaoAutenticadoException(CREDENCIAIS_INVALIDAS);
        }
        if (!usuario.isAtivo()) {
            // Só informa o motivo a quem conhece a senha, para não revelar contas desativadas
            throw new NaoAutenticadoException("Usuário desativado. Procure o administrador.");
        }
        return new LoginResponse(tokenService.gerar(usuario.getId()), mapeador.usuario(usuario));
    }
}
