package br.com.planosdevoo.aplicacao.dto;

import java.time.LocalDateTime;
import java.util.List;

public record VagasDisponiveisDTO(
        String aeroporto,
        LocalDateTime inicio,
        LocalDateTime fim,
        List<SlotDTO> slotsConsultados,
        int totalDeVagas,
        int quantidadeDisponivel,
        List<Integer> vagasDisponiveis,
        List<Integer> vagasOcupadas) {
}
