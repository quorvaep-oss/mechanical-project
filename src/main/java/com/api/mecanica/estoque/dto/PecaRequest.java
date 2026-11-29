package com.api.mecanica.estoque.dto;

import com.api.mecanica.estoque.UnidadeMedida;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** O saldo em estoque não é informado aqui: ele só muda por movimentação. */
public record PecaRequest(
        @NotBlank @Size(max = 40) String codigo,
        @NotBlank @Size(max = 150) String descricao,
        @Size(max = 60) String marca,
        @NotNull UnidadeMedida unidade,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal precoCusto,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal precoVenda,
        @NotNull @PositiveOrZero @Digits(integer = 9, fraction = 3) BigDecimal estoqueMinimo
) {
}
