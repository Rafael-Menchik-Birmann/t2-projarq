package br.com.planosdevoo.registro.infra.adapters.in.rest.dto;

import com.fasterxml.jackson.databind.JsonNode;

/** Registro completo: resumo + cópia integral da mensagem recebida ({@code conteudo}). */
public record RegistroResponse(RegistroResumoResponse registro, JsonNode conteudo) {
}
