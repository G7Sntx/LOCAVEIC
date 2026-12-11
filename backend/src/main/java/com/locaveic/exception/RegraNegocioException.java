package com.locaveic.exception;

/** Violação de regra de negócio ou dado inválido (HTTP 400). A mensagem é exibida ao usuário. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
