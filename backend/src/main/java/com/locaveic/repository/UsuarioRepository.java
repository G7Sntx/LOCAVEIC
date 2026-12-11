package com.locaveic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locaveic.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByLoginAndIdNot(String login, Long id);

    long countByPerfilAndAtivoTrue(com.locaveic.model.PerfilUsuario perfil);

    List<Usuario> findAllByOrderByNome();
}
