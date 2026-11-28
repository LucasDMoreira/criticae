package com.ads.criticae.exception;

/**
 * Lançada quando uma regra de negócio ou validação é violada.
 * Os controllers vão capturá-la e exibir a mensagem na tela.
 */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}