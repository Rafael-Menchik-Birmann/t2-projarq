package br.com.planosdevoo.dominio.ocupacao;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Porta de persistência das reservas de altitudes e vagas. */
public interface RepositorioReservas {

    /** Reservas (de qualquer altitude) da aerovia nos slots informados. */
    List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> iniciosDosSlots);

    /** Reservas de vagas do aeroporto nos slots informados. */
    List<ReservaVaga> reservasDeVagasDoAeroporto(String codigoAeroporto, Collection<LocalDateTime> iniciosDosSlots);

    /** Todas as reservas com slot iniciando em [inicio, fim). */
    List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim);

    List<Reserva> reservasDoPlano(Long planoId);

    /**
     * Grava as reservas e sincroniza imediatamente com o banco, para que eventuais
     * violações das restrições de unicidade ocorram dentro da transação da aprovação.
     */
    void salvarTodas(List<? extends Reserva> reservas);

    /** Remove todas as reservas do plano; devolve a quantidade removida. */
    int removerDoPlano(Long planoId);
}
