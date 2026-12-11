package com.locaveic.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.locaveic.model.PerfilUsuario;

/**
 * Restringe um endpoint (ou controller inteiro) aos perfis informados.
 * Sem a anotação, basta estar autenticado.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface RequerPerfil {
    PerfilUsuario[] value();
}
