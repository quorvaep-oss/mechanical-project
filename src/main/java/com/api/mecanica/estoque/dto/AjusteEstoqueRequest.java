package com.api.mecanica.estoque.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Ajuste de inventário: informa o saldo contado fisicamente. O motivo é obrigatório. */
public record AjusteEstoqueRequest(
        @NotNull Long pecaId,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal novoSaldo,
        @NotBlank @Size(max = 255) String observacao
) {
}
