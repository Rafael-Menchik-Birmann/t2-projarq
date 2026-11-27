package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OcupacaoDoDiaResponse(LocalDate data, int totalDeAerovias, int aeroviasComOcupacao,
                                    List<AeroviaOcupada> aerovias, List<AeroportoOcupado> aeroportos) {

    public record AeroviaOcupada(String aerovia, String origem, String destino, List<ItemAltitude> reservas) {
    }

    public record ItemAltitude(LocalDateTime slot, int altitudePes, Long plano) {
    }

    public record AeroportoOcupado(String aeroporto, List<ItemVaga> reservas) {
    }

    public record ItemVaga(LocalDateTime slot, int vaga, Long plano) {
    }
}
