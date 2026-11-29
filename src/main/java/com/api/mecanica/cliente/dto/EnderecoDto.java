package com.api.mecanica.cliente.dto;

import com.api.mecanica.cliente.Endereco;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoDto(
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve ter 8 dígitos") String cep,
        @Size(max = 150) String logradouro,
        @Size(max = 20) String numero,
        @Size(max = 100) String complemento,
        @Size(max = 100) String bairro,
        @Size(max = 100) String cidade,
        @Pattern(regexp = "[A-Za-z]{2}", message = "UF deve ter 2 letras") String uf
) {

    public static EnderecoDto de(Endereco e) {
        if (e == null) {
            return null;
        }
        return new EnderecoDto(e.getCep(), e.getLogradouro(), e.getNumero(), e.getComplemento(),
                e.getBairro(), e.getCidade(), e.getUf());
    }

    public Endereco paraEntidade() {
        String cepLimpo = cep == null ? null : cep.replace("-", "");
        String ufMaiuscula = uf == null ? null : uf.toUpperCase();
        return new Endereco(cepLimpo, logradouro, numero, complemento, bairro, cidade, ufMaiuscula);
    }
}
