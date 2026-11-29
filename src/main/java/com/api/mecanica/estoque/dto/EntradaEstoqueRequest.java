package com.api.mecanica.estoque.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EntradaEstoqueRequest(
        @NotNull Long pecaId,
        @NotNull @Positive @Digits(integer = 9, fraction = 3) BigDecimal quantidade,
        @Size(max = 255) String observacao
) {
}
