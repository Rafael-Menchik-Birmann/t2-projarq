package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.ocupacao.OcupacaoDoDia;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** UC15/16 — altitudes e vagas disponíveis num período, e panorama de ocupação de um dia. Nada é reservado. */
public interface ConsultarDisponibilidadeUseCase {

    AltitudesDisponiveis altitudes(String aerovia, LocalDateTime inicio, LocalDateTime fim);

    VagasDisponiveis vagas(String aeroporto, LocalDateTime inicio, LocalDateTime fim);

    OcupacaoDoDia ocupacaoDoDia(LocalDate data);
}
