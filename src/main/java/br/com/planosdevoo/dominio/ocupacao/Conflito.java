package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.tempo.SlotHorario;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Recurso necessário a um trecho que já está reservado por outro(s) plano(s) em algum slot. */
public record Conflito(int trecho, TipoRecurso tipo, String recurso, List<SlotHorario> slotsOcupados, Set<Long> planosConflitantes) {

    public enum TipoRecurso { ALTITUDE, VAGA }

    public Conflito {
        slotsOcupados = List.copyOf(slotsOcupados);
        planosConflitantes = Set.copyOf(planosConflitantes);
    }

    public String mensagem() {
        String slots = slotsOcupados.stream().map(SlotHorario::toString).collect(Collectors.joining(", "));
        String planos = planosConflitantes.stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));
        String oQue = tipo == TipoRecurso.ALTITUDE ? "Altitude " + recurso : "Vaga " + recurso;
        return oQue + " indisponível no(s) slot(s) " + slots + " (reservada pelo(s) plano(s) " + planos + ").";
    }
}
