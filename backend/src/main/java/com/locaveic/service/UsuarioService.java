package com.locaveic.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.UsuarioRequest;
import com.locaveic.dto.UsuarioResponse;
import com.locaveic.exception.ConflitoException;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.PerfilUsuario;
import com.locaveic.model.Usuario;
import com.locaveic.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final UsuarioRepository usuarioRepository;
    private final FilialService filialService;
    private final PasswordEncoder passwordEncoder;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByNome().stream().map(mapeador::usuario).toList();
    }

    public UsuarioResponse criar(UsuarioRequest r) {
        String login = normalizarLogin(r.login());
        if (usuarioRepository.existsByLogin(login)) {
            throw new ConflitoException("Já existe um usuário com o login \"" + login + "\".");
        }
        if (r.senha() == null || r.senha().length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException("Informe a senha com no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        Usuario u = new Usuario();
        u.setSenhaHash(passwordEncoder.encode(r.senha()));
        preencher(u, r, login);
        return mapeador.usuario(usuarioRepository.save(u));
    }

    public UsuarioResponse atualizar(Long id, UsuarioRequest r) {
        Usuario u = buscar(id);
        String login = normalizarLogin(r.login());
        if (usuarioRepository.existsByLoginAndIdNot(login, id)) {
            throw new ConflitoException("Já existe um usuário com o login \"" + login + "\".");
        }
        if (u.isAtivo() && u.getPerfil() == PerfilUsuario.ADMINISTRADOR && r.perfil() != PerfilUsuario.ADMINISTRADOR) {
            garantirOutroAdministrador();
        }
        if (r.senha() != null && !r.senha().isBlank()) {
            if (r.senha().length() < TAMANHO_MINIMO_SENHA) {
                throw new RegraNegocioException("A senha deve ter no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres.");
            }
            u.setSenhaHash(passwordEncoder.encode(r.senha()));
        }
        preencher(u, r, login);
        return mapeador.usuario(usuarioRepository.save(u));
    }

    /** Desativar impede o acesso, mas mantém o registro para preservar o histórico (sem exclusão física). */
    public UsuarioResponse definirAtivo(Long id, boolean ativo, Usuario logado) {
        Usuario u = buscar(id);
        if (!ativo) {
            if (u.getId().equals(logado.getId())) {
                throw new RegraNegocioException("Você não pode desativar o próprio usuário.");
            }
            if (u.isAtivo() && u.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
                garantirOutroAdministrador();
            }
        }
        u.setAtivo(ativo);
        return mapeador.usuario(usuarioRepository.save(u));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    private void garantirOutroAdministrador() {
        if (usuarioRepository.countByPerfilAndAtivoTrue(PerfilUsuario.ADMINISTRADOR) <= 1) {
            throw new RegraNegocioException("Deve existir ao menos um administrador ativo no sistema.");
        }
    }

    private void preencher(Usuario u, UsuarioRequest r, String login) {
        u.setNome(r.nome().trim());
        u.setLogin(login);
        u.setPerfil(r.perfil());
        u.setFilial(r.filialId() == null ? null : filialService.buscarAtiva(r.filialId()));
    }

    private String normalizarLogin(String login) {
        return login.trim().toLowerCase();
    }
}
