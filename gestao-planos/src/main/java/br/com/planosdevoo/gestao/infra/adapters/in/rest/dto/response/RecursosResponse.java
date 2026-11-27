package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.util.List;

public record RecursosResponse(List<UsoAltitude> altitudes, List<UsoVaga> vagas) {

    public record UsoAltitude(int trecho, String aerovia, int altitudePes, List<SlotResponse> slots) {
    }

    public record UsoVaga(int trecho, String aeroporto, int vaga, List<SlotResponse> slots) {
    }
}
