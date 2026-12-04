package com.api.mecanica.cliente.dto;

import com.api.mecanica.cliente.Cliente;
import com.api.mecanica.cliente.TipoPessoa;

import java.time.LocalDateTime;

public record ClienteResponse(
        Long id,
        TipoPessoa tipoPessoa,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        EnderecoDto endereco,
        boolean ativo,
        LocalDateTime criadoEm
) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getId(), c.getTipoPessoa(), c.getNome(), c.getCpfCnpj(),
                c.getTelefone(), c.getEmail(), EnderecoDto.de(c.getEndereco()), c.isAtivo(),
                c.getCriadoEm());
    }
}
