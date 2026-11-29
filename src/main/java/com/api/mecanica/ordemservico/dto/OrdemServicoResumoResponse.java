package com.api.mecanica.ordemservico.dto;

import com.api.mecanica.ordemservico.OrdemServico;
import com.api.mecanica.ordemservico.StatusOS;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Linha da listagem de OS (sem orçamentos e itens). */
public record OrdemServicoResumoResponse(
        Long id,
        String numero,
        StatusOS status,
        String clienteNome,
        List<String> placas,
        LocalDateTime dataAbertura,
        LocalDateTime dataPrevisao,
        BigDecimal valorTotal
) {

    public static OrdemServicoResumoResponse de(OrdemServico os) {
        List<String> placas = os.getVeiculos().stream().map(v -> v.getVeiculo().getPlaca()).toList();
        return new OrdemServicoResumoResponse(os.getId(), os.getNumero(), os.getStatus(),
                os.getCliente().getNome(), placas, os.getDataAbertura(), os.getDataPrevisao(), os.getValorTotal());
    }
}
