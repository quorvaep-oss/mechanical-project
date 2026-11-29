package com.api.mecanica.shared.exception;

/**
 * Lançada quando uma regra de negócio é violada (ex.: estoque insuficiente,
 * transição de status inválida). É convertida em HTTP 422.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
