package com.api.mecanica.integracao.fipe.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Resposta de /marcas/{marca}/modelos: lista de modelos e de anos da marca. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FipeModelosResponse(List<FipeItem> modelos, List<FipeItem> anos) {
}
