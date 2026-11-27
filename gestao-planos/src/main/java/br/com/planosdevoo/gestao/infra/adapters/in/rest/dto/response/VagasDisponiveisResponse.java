package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record VagasDisponiveisResponse(String aeroporto, LocalDateTime inicio, LocalDateTime fim,
                                       List<SlotResponse> slotsConsultados, int totalDeVagas, int quantidadeDisponivel,
                                       List<Integer> vagasDisponiveis, List<Integer> vagasOcupadas) {
}
