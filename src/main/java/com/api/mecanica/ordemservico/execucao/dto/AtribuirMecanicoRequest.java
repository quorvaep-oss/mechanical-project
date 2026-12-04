package com.api.mecanica.ordemservico.execucao.dto;

import jakarta.validation.constraints.NotNull;

public record AtribuirMecanicoRequest(@NotNull Long mecanicoId) {
}
