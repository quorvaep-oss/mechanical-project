package com.api.mecanica.ordemservico.pagamento.dto;

import com.api.mecanica.ordemservico.pagamento.FormaPagamento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PagamentoRequest(
        @NotNull FormaPagamento forma,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal valor,
        @Min(1) @Max(24) Integer parcelas,
        @Size(max = 255) String observacao
) {
}
