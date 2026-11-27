package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

public record TrechoResponse(int ordem, String aerovia, String origem, String destino, double distanciaKm, int altitudePes,
                             LocalDateTime entradaPrevista, long duracaoMin, LocalDateTime chegadaPrevista,
                             AoChegarDetalhe aoChegar, LocalDateTime entradaEsperadaNaProxima) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AoChegarDetalhe(String tipo, String aeroporto, Integer vaga, Integer permanenciaMin,
                                  LocalDateTime inicioEmSolo, LocalDateTime fimEmSolo) {
    }
}
