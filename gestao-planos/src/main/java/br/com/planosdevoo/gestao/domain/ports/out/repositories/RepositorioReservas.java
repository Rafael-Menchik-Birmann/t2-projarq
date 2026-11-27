package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Porta de saída: persistência das reservas de altitudes e vagas (ocupação, propriedade da gestão). */
public interface RepositorioReservas {

    List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> iniciosDosSlots);

    List<ReservaVaga> reservasDeVagasDoAeroporto(String codigoAeroporto, Collection<LocalDateTime> iniciosDosSlots);

    /** Todas as reservas com slot iniciando em [inicio, fim). */
    List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim);

    List<Reserva> reservasDoPlano(Long planoId);

    /**
     * Grava as reservas imediatamente. Se algum recurso já estiver reservado no mesmo slot por outro
     * plano, lança {@code ConflitoDeReservaException} (a unidade de trabalho é desfeita).
     */
    void salvarTodas(List<? extends Reserva> reservas);

    /** Remove todas as reservas do plano; devolve a quantidade removida. */
    int removerDoPlano(Long planoId);
}
