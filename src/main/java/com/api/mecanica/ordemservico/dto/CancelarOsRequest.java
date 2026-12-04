package com.api.mecanica.ordemservico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelarOsRequest(@NotBlank @Size(max = 255) String motivo) {
}
