package com.api.mecanica.integracao.brasilapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Campos usados da resposta de GET /cnpj/v1/{cnpj} da BrasilAPI. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CnpjBrasilApiResponse(
        String cnpj,
        @JsonProperty("razao_social") String razaoSocial,
        @JsonProperty("nome_fantasia") String nomeFantasia,
        @JsonProperty("descricao_situacao_cadastral") String situacaoCadastral,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String municipio,
        String uf,
        @JsonProperty("ddd_telefone_1") String telefone,
        String email
) {
}
