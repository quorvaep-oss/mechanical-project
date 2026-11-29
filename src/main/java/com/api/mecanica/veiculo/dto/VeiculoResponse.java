package com.api.mecanica.veiculo.dto;

import com.api.mecanica.veiculo.TipoVeiculo;
import com.api.mecanica.veiculo.Veiculo;

public record VeiculoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        TipoVeiculo tipo,
        String placa,
        String marca,
        String modelo,
        String codigoFipe,
        Integer anoFabricacao,
        Integer anoModelo,
        String chassi,
        String renavam,
        Integer eixos,
        Long kmAtual,
        boolean ativo
) {

    public static VeiculoResponse de(Veiculo v) {
        return new VeiculoResponse(v.getId(), v.getCliente().getId(), v.getCliente().getNome(),
                v.getTipo(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getCodigoFipe(),
                v.getAnoFabricacao(), v.getAnoModelo(), v.getChassi(), v.getRenavam(), v.getEixos(),
                v.getKmAtual(), v.isAtivo());
    }
}
