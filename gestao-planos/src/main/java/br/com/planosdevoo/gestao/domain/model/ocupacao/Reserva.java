package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;

/**
 * Reserva de um recurso (altitude de aerovia ou vaga de aeroporto) por um slot de uma hora,
 * efetivada na aprovação de um plano. Uma reserva por recurso e por slot.
 */
public sealed interface Reserva permits ReservaAerovia, ReservaVaga {

    Long planoId();

    SlotHorario slot();
}
