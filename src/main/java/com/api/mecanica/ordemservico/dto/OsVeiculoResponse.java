package com.api.mecanica.ordemservico.dto;

import com.api.mecanica.ordemservico.NivelCombustivel;
import com.api.mecanica.ordemservico.OrdemServicoVeiculo;
import com.api.mecanica.veiculo.TipoVeiculo;

/** Unidade na OS. O {@code id} (osVeiculoId) é usado ao lançar itens no orçamento. */
public record OsVeiculoResponse(
        Long id,
        Long veiculoId,
        String placa,
        TipoVeiculo tipo,
        String modelo,
        Long kmEntrada,
        NivelCombustivel nivelCombustivel,
        String avarias
) {

    public static OsVeiculoResponse de(OrdemServicoVeiculo osv) {
        var v = osv.getVeiculo();
        return new OsVeiculoResponse(osv.getId(), v.getId(), v.getPlaca(), v.getTipo(), v.getModelo(),
                osv.getKmEntrada(), osv.getNivelCombustivel(), osv.getAvarias());
    }
}
