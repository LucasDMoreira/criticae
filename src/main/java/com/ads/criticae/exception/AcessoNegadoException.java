package com.ads.criticae.exception;

/**
 * Lançada quando o usuário tenta acessar algo que o seu perfil não permite
 * (ex.: usuário comum tentando criar um filme).
 * HERANÇA: é uma RegraNegocioException, mas tratada à parte para responder com HTTP 403.
 */
public class AcessoNegadoException extends RegraNegocioException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}