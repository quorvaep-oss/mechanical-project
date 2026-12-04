package com.api.mecanica.integracao.brasilapi;

import com.api.mecanica.cliente.dto.EnderecoDto;

/** Nosso formato para pré-preencher o cadastro de um cliente PJ. */
public record ConsultaCnpjResponse(
        String cnpj,
        String razaoSocial,
        String nomeFantasia,
        String situacaoCadastral,
        String telefone,
        String email,
        EnderecoDto endereco
) {
}
