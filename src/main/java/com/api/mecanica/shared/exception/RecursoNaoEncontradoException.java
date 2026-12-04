package com.api.mecanica.shared.exception;

/**
 * Lançada quando um recurso buscado pelo id (ou outra chave) não existe.
 * É convertida em HTTP 404 pelo {@link GlobalExceptionHandler}.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public static RecursoNaoEncontradoException de(String recurso, Object id) {
        return new RecursoNaoEncontradoException(recurso + " não encontrado(a): " + id);
    }
}
