package com.api.mecanica.ordemservico.orcamento.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Item de peça. Sem valorUnitario, usa o preço de venda da peça. */
public record ItemPecaRequest(
        @NotNull Long osVeiculoId,
        @NotNull Long pecaId,
        @NotNull @Positive @Digits(integer = 9, fraction = 3) BigDecimal quantidade,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal valorUnitario
) {
}
