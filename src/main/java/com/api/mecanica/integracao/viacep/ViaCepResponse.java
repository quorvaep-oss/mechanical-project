package com.api.mecanica.integracao.viacep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Formato devolvido pelo ViaCEP. Quando o CEP não existe vem só {"erro": true}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ViaCepResponse(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,
        Boolean erro
) {

    public boolean naoEncontrado() {
        return Boolean.TRUE.equals(erro);
    }
}
