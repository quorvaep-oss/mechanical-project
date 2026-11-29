package com.api.mecanica.veiculo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AtualizarKmRequest(@NotNull @PositiveOrZero Long km) {
}
