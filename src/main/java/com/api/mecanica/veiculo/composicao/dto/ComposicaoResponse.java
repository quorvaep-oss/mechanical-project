package com.api.mecanica.veiculo.composicao.dto;

import com.api.mecanica.veiculo.TipoVeiculo;
import com.api.mecanica.veiculo.composicao.Composicao;
import com.api.mecanica.veiculo.composicao.TipoComposicao;

import java.time.LocalDate;
import java.util.List;

public record ComposicaoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        TipoComposicao tipo,
        String descricao,
        boolean ativa,
        LocalDate dataMontagem,
        LocalDate dataDesmontagem,
        List<Unidade> unidades
) {

    public record Unidade(Integer posicao, Long veiculoId, String placa, TipoVeiculo tipo, String modelo) {
    }

    public static ComposicaoResponse de(Composicao c) {
        List<Unidade> unidades = c.getUnidades().stream()
                .map(u -> new Unidade(u.getPosicao(), u.getVeiculo().getId(), u.getVeiculo().getPlaca(),
                        u.getVeiculo().getTipo(), u.getVeiculo().getModelo()))
                .toList();
        return new ComposicaoResponse(c.getId(), c.getCliente().getId(), c.getCliente().getNome(),
                c.getTipo(), c.getDescricao(), c.isAtiva(), c.getDataMontagem(), c.getDataDesmontagem(),
                unidades);
    }
}
