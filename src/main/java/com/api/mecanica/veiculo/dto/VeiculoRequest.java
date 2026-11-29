package com.api.mecanica.veiculo.dto;

import com.api.mecanica.shared.validation.Placa;
import com.api.mecanica.veiculo.TipoVeiculo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VeiculoRequest(
        @NotNull Long clienteId,
        @NotNull TipoVeiculo tipo,
        @NotBlank @Placa String placa,
        @NotBlank @Size(max = 60) String marca,
        @NotBlank @Size(max = 120) String modelo,
        @Size(max = 10) String codigoFipe,
        @Min(1950) @Max(2100) Integer anoFabricacao,
        @Min(1950) @Max(2100) Integer anoModelo,
        @Size(max = 17) String chassi,
        @Size(max = 11) String renavam,
        @Min(1) @Max(12) Integer eixos,
        @PositiveOrZero Long kmAtual
) {
}
