package com.api.mecanica.ordemservico.orcamento.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Item de serviço. Descrição, horas e valor são opcionais: se vierem vazios,
 * usa os valores padrão do catálogo.
 *
 * @param osVeiculoId id da unidade na OS (campo "id" em veiculos do detalhe da OS)
 */
public record ItemServicoRequest(
        @NotNull Long osVeiculoId,
        @NotNull Long servicoId,
        @Size(max = 150) String descricao,
        @DecimalMin("0.1") @Digits(integer = 3, fraction = 2) BigDecimal horasEstimadas,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal valor
) {
}
