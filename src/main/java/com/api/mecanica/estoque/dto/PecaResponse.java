package com.api.mecanica.estoque.dto;

import com.api.mecanica.estoque.Peca;
import com.api.mecanica.estoque.UnidadeMedida;

import java.math.BigDecimal;

public record PecaResponse(
        Long id,
        String codigo,
        String descricao,
        String marca,
        UnidadeMedida unidade,
        BigDecimal precoCusto,
        BigDecimal precoVenda,
        BigDecimal quantidadeEstoque,
        BigDecimal estoqueMinimo,
        boolean abaixoDoMinimo,
        boolean ativo
) {

    public static PecaResponse de(Peca p) {
        return new PecaResponse(p.getId(), p.getCodigo(), p.getDescricao(), p.getMarca(), p.getUnidade(),
                p.getPrecoCusto(), p.getPrecoVenda(), p.getQuantidadeEstoque(), p.getEstoqueMinimo(),
                p.abaixoDoMinimo(), p.isAtivo());
    }
}
