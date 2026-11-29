package com.api.mecanica.veiculo.composicao.dto;

import com.api.mecanica.veiculo.composicao.TipoComposicao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record ComposicaoRequest(
        @NotNull Long clienteId,
        @NotNull TipoComposicao tipo,
        @Size(max = 150) String descricao,
        LocalDate dataMontagem,
        @NotNull @Size(min = 2, max = 9) List<@Valid Unidade> unidades
) {

    public record Unidade(@NotNull Long veiculoId, @NotNull @Min(1) Integer posicao) {
    }
}
