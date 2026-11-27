package br.com.planosdevoo.gestao.domain.model.ocupacao;

import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos.UsoDeAltitude;
import br.com.planosdevoo.gestao.domain.model.ocupacao.NecessidadesDeRecursos.UsoDeVaga;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import br.com.planosdevoo.gestao.domain.model.tempo.SlotHorario;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Serviço de domínio responsável pela ocupação de altitudes nas aerovias e de vagas nos aeroportos,
 * controlada em slots de uma hora alinhados à hora cheia. Calcula disponibilidade, detecta conflitos,
 * efetiva reservas (na aprovação) e as libera (no cancelamento). Não controla transações: o caso de
 * uso define a unidade de trabalho que torna a aprovação integral.
 */
public class ControleDeOcupacao {

    private final RepositorioReservas reservas;

    public ControleDeOcupacao(RepositorioReservas reservas) {
        this.reservas = Objects.requireNonNull(reservas);
    }

    /** Altitudes livres na aerovia em TODOS os slots do período. */
    public List<Altitude> altitudesDisponiveis(String aeroviaId, IntervaloDeTempo periodo) {
        Set<Altitude> ocupadas = reservas.reservasDaAerovia(aeroviaId, inicios(periodo.slots())).stream()
                .map(ReservaAerovia::altitude)
                .collect(Collectors.toSet());
        return Altitude.todas().stream().filter(a -> !ocupadas.contains(a)).toList();
    }

    /** Números das vagas cadastradas no aeroporto que estão livres em TODOS os slots do período. */
    public List<Integer> vagasDisponiveis(DadosDoAeroporto aeroporto, IntervaloDeTempo periodo) {
        Set<Integer> ocupadas = reservas.reservasDeVagasDoAeroporto(aeroporto.codigo(), inicios(periodo.slots())).stream()
                .map(r -> r.vaga().numero())
                .collect(Collectors.toSet());
        return aeroporto.vagas().stream().filter(n -> !ocupadas.contains(n)).toList();
    }

    public NecessidadesDeRecursos necessidadesDe(PlanoDeVoo plano) {
        List<UsoDeAltitude> altitudes = new ArrayList<>();
        List<UsoDeVaga> vagas = new ArrayList<>();
        for (Trecho trecho : plano.getPercurso()) {
            altitudes.add(new UsoDeAltitude(trecho.getOrdem(), trecho.getAerovia().id(), trecho.getAltitude(),
                    trecho.usoDaAerovia().slots()));
            if (trecho.getAoChegar() instanceof Pouso pouso) {
                vagas.add(new UsoDeVaga(trecho.getOrdem(), pouso.vaga(), pouso.periodoEmSolo(trecho.getChegada()).slots()));
            }
        }
        return new NecessidadesDeRecursos(altitudes, vagas);
    }

    /** Conflitos com reservas de OUTROS planos, considerando a ocupação no momento da consulta. */
    public List<Conflito> conflitos(PlanoDeVoo plano) {
        NecessidadesDeRecursos necessidades = necessidadesDe(plano);
        List<Conflito> conflitos = new ArrayList<>();
        for (UsoDeAltitude uso : necessidades.altitudes()) {
            List<ReservaAerovia> ocupantes = reservas.reservasDaAerovia(uso.aeroviaId(), inicios(uso.slots())).stream()
                    .filter(r -> r.altitude().equals(uso.altitude()))
                    .filter(r -> !deMesmoPlano(r, plano))
                    .toList();
            if (!ocupantes.isEmpty()) {
                conflitos.add(new Conflito(uso.trecho(), Conflito.TipoRecurso.ALTITUDE,
                        uso.altitude().pes() + " pés da aerovia " + uso.aeroviaId(), slotsDe(ocupantes), planosDe(ocupantes)));
            }
        }
        for (UsoDeVaga uso : necessidades.vagas()) {
            List<ReservaVaga> ocupantes = reservas.reservasDeVagasDoAeroporto(uso.vaga().aeroporto(), inicios(uso.slots())).stream()
                    .filter(r -> r.vaga().equals(uso.vaga()))
                    .filter(r -> !deMesmoPlano(r, plano))
                    .toList();
            if (!ocupantes.isEmpty()) {
                conflitos.add(new Conflito(uso.trecho(), Conflito.TipoRecurso.VAGA,
                        uso.vaga().numero() + " do aeroporto " + uso.vaga().aeroporto(), slotsDe(ocupantes), planosDe(ocupantes)));
            }
        }
        return conflitos;
    }

    /**
     * Efetiva as reservas de todos os recursos do plano. Um mesmo recurso/slot usado mais de uma vez
     * pelo próprio plano gera uma única reserva. Se outro plano reservar o mesmo recurso
     * concorrentemente, a persistência recusa a gravação e a unidade de trabalho é desfeita.
     */
    public List<Reserva> reservar(PlanoDeVoo plano) {
        Objects.requireNonNull(plano.getId(), "o plano precisa estar persistido para reservar recursos");
        NecessidadesDeRecursos necessidades = necessidadesDe(plano);
        Map<String, Reserva> porRecursoESlot = new LinkedHashMap<>();
        for (UsoDeAltitude uso : necessidades.altitudes()) {
            for (SlotHorario slot : uso.slots()) {
                porRecursoESlot.putIfAbsent("A|" + uso.aeroviaId() + "|" + uso.altitude().pes() + "|" + slot.inicio(),
                        new ReservaAerovia(plano.getId(), slot, uso.aeroviaId(), uso.altitude()));
            }
        }
        for (UsoDeVaga uso : necessidades.vagas()) {
            for (SlotHorario slot : uso.slots()) {
                porRecursoESlot.putIfAbsent("V|" + uso.vaga() + "|" + slot.inicio(),
                        new ReservaVaga(plano.getId(), slot, uso.vaga()));
            }
        }
        List<Reserva> novas = List.copyOf(porRecursoESlot.values());
        reservas.salvarTodas(novas);
        return novas;
    }

    /** Libera todas as reservas do plano (cancelamento). */
    public int liberar(PlanoDeVoo plano) {
        return reservas.removerDoPlano(plano.getId());
    }

    private static boolean deMesmoPlano(Reserva reserva, PlanoDeVoo plano) {
        return plano.getId() != null && plano.getId().equals(reserva.planoId());
    }

    private static List<LocalDateTime> inicios(List<SlotHorario> slots) {
        return slots.stream().map(SlotHorario::inicio).toList();
    }

    private static List<SlotHorario> slotsDe(List<? extends Reserva> ocupantes) {
        return new ArrayList<>(ocupantes.stream().map(Reserva::slot).collect(Collectors.toCollection(TreeSet::new)));
    }

    private static Set<Long> planosDe(List<? extends Reserva> ocupantes) {
        return ocupantes.stream().map(Reserva::planoId).collect(Collectors.toSet());
    }
}
