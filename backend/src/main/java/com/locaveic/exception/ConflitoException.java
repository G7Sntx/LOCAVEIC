package com.locaveic.exception;

/** Conflito com o estado atual dos dados, como veículo já reservado no período (HTTP 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
