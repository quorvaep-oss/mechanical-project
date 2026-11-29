package com.api.mecanica.ordemservico.dto;

import com.api.mecanica.ordemservico.StatusOS;
import jakarta.validation.constraints.NotNull;

public record AlterarStatusRequest(@NotNull StatusOS status) {
}
