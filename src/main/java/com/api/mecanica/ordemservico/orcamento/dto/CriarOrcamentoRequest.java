package com.api.mecanica.ordemservico.orcamento.dto;

import jakarta.validation.constraints.Size;

public record CriarOrcamentoRequest(@Size(max = 500) String observacao) {
}
