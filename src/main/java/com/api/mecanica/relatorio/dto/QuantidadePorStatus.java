package com.api.mecanica.relatorio.dto;

import com.api.mecanica.ordemservico.StatusOS;

public record QuantidadePorStatus(StatusOS status, Long quantidade) {
}
