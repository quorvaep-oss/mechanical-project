package com.api.mecanica.ordemservico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DiagnosticoRequest(@NotBlank @Size(max = 2000) String diagnostico) {
}
