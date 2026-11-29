package com.api.mecanica.ordemservico.dto;

import com.api.mecanica.ordemservico.NivelCombustivel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Check-in. Informe as unidades em {@code veiculos} e/ou uma {@code composicaoId}:
 * com a composição, todas as unidades dela entram na OS (os dados de check-in de
 * cada uma podem ser enviados em {@code veiculos}).
 */
public record AbrirOsRequest(
        @NotNull Long clienteId,
        Long composicaoId,
        List<@Valid VeiculoEntrada> veiculos,
        @NotBlank @Size(max = 1000) String queixaCliente,
        LocalDateTime dataPrevisao
) {

    public record VeiculoEntrada(
            @NotNull Long veiculoId,
            @PositiveOrZero Long kmEntrada,
            NivelCombustivel nivelCombustivel,
            @Size(max = 1000) String avarias
    ) {
    }
}
