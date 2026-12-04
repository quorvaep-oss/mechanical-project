package com.api.mecanica.catalogo.dto;

import com.api.mecanica.catalogo.CategoriaServico;
import com.api.mecanica.catalogo.Servico;

import java.math.BigDecimal;

public record ServicoResponse(
        Long id,
        String descricao,
        CategoriaServico categoria,
        BigDecimal tempoPadraoHoras,
        BigDecimal valorPadrao,
        boolean ativo
) {

    public static ServicoResponse de(Servico s) {
        return new ServicoResponse(s.getId(), s.getDescricao(), s.getCategoria(), s.getTempoPadraoHoras(),
                s.getValorPadrao(), s.isAtivo());
    }
}
