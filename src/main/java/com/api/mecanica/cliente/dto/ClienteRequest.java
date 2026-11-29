package com.api.mecanica.cliente.dto;

import com.api.mecanica.cliente.TipoPessoa;
import com.api.mecanica.shared.validation.CpfCnpj;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotNull TipoPessoa tipoPessoa,
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @CpfCnpj String cpfCnpj,
        @Size(max = 20) String telefone,
        @Email @Size(max = 160) String email,
        @Valid EnderecoDto endereco
) {
}
