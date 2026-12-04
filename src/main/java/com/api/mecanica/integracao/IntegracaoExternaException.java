package com.api.mecanica.integracao;

/** Falha ao consultar uma API externa (fora do ar, timeout, resposta inesperada). Vira HTTP 502. */
public class IntegracaoExternaException extends RuntimeException {

    public IntegracaoExternaException(String servico, Throwable causa) {
        super("Não foi possível consultar o serviço " + servico + ". Tente novamente mais tarde.", causa);
    }
}
