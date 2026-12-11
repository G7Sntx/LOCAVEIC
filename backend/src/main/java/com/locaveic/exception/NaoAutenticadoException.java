package com.locaveic.exception;

/** Requisição sem token válido ou usuário desativado (HTTP 401). */
public class NaoAutenticadoException extends RuntimeException {
    public NaoAutenticadoException(String mensagem) {
        super(mensagem);
    }
}
