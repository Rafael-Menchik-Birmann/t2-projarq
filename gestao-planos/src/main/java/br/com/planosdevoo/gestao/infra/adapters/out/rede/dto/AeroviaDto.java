package br.com.planosdevoo.gestao.infra.adapters.out.rede.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** DTO de transporte (GET /api/aerovias/{id}). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AeroviaDto(String id, String origem, String destino, double distanciaKm) {
}
