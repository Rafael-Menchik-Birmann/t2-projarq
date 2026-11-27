package br.com.planosdevoo.gestao.infra.adapters.out.rede.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** DTO de transporte (GET /api/aeroportos/{codigo}/vagas). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record VagaDto(String aeroporto, int numero, String identificador) {
}
