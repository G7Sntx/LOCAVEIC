package com.locaveic.security;

import java.util.Arrays;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.locaveic.exception.AcessoNegadoException;
import com.locaveic.exception.NaoAutenticadoException;
import com.locaveic.model.Usuario;
import com.locaveic.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * Exige token válido em /api/** (exceto login e health), carrega o usuário ativo e aplica
 * a restrição por perfil declarada com {@link RequerPerfil}.
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    /** Nome do atributo da requisição com o {@link Usuario} autenticado. */
    public static final String ATRIBUTO_USUARIO = "usuarioLogado";

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            throw new NaoAutenticadoException("Autenticação necessária. Entre no sistema.");
        }
        Long usuarioId = tokenService.validar(cabecalho.substring(7).trim())
                .orElseThrow(() -> new NaoAutenticadoException("Sessão inválida ou expirada. Entre novamente."));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new NaoAutenticadoException("Usuário desativado ou inexistente."));
        request.setAttribute(ATRIBUTO_USUARIO, usuario);

        if (handler instanceof HandlerMethod metodo) {
            RequerPerfil exigido = metodo.getMethodAnnotation(RequerPerfil.class);
            if (exigido == null) {
                exigido = metodo.getBeanType().getAnnotation(RequerPerfil.class);
            }
            if (exigido != null && !Arrays.asList(exigido.value()).contains(usuario.getPerfil())) {
                throw new AcessoNegadoException("Seu perfil (" + usuario.getPerfil()
                        + ") não tem permissão para esta operação.");
            }
        }
        return true;
    }
}
