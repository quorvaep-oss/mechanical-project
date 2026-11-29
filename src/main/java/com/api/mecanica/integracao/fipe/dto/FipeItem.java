package com.api.mecanica.integracao.fipe.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Marca, modelo ou ano na Tabela FIPE: código + nome. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FipeItem(String codigo, String nome) {
}
