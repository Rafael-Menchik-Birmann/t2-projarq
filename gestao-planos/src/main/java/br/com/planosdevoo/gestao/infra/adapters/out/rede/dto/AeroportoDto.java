package br.com.planosdevoo.gestao.infra.adapters.out.rede.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** DTO de transporte do contrato HTTP do cadastro (GET /api/aeroportos/{codigo}). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AeroportoDto(String codigo, String nome, int quantidadeVagas) {
}
