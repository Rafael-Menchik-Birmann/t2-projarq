package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.util.List;

public record ValidacaoResponse(Long planoId, boolean valido, List<ViolacaoResponse> violacoes, RecursosResponse recursosNecessarios) {

    public record ViolacaoResponse(String categoria, String codigo, Integer trecho, String mensagem) {
    }
}
