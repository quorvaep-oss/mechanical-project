package com.api.mecanica.catalogo.dto;

import com.api.mecanica.catalogo.CategoriaServico;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ServicoRequest(
        @NotBlank @Size(max = 150) String descricao,
        @NotNull CategoriaServico categoria,
        @NotNull @DecimalMin("0.1") @Digits(integer = 3, fraction = 2) BigDecimal tempoPadraoHoras,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal valorPadrao
) {
}
