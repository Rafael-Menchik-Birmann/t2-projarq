package br.com.planosdevoo.dominio.ocupacao;

import br.com.planosdevoo.dominio.ocupacao.NecessidadesDeRecursos.UsoDeAltitude;
import br.com.planosdevoo.dominio.ocupacao.NecessidadesDeRecursos.UsoDeVaga;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.Pouso;
import br.com.planosdevoo.dominio.planos.Trecho;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;
import br.com.planosdevoo.dominio.tempo.SlotHorario;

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
 * Serviço de domínio responsável pela ocupação de altitudes nas aerovias e de vagas nos
 * aeroportos, controlada em slots de uma hora alinhados à hora cheia.
 * <p>
 * Calcula disponibilidade, detecta conflitos, efetiva reservas (na aprovação) e as
 * libera (no cancelamento). Não controla transações: quem o utiliza (serviços de
 * aplicação) define a fronteira transacional que torna a aprovação integral.
 */
public class ControleDeOcupacao {

    private final RepositorioReservas reservas;

    public ControleDeOcupacao(RepositorioReservas reservas) {
        this.reservas = Objects.requireNonNull(reservas);
    }

    // ------------------------------------------------------------------ consultas de disponibilidade

    /** Altitudes livres na aerovia em TODOS os slots do período. */
    public List<Altitude> altitudesDisponiveis(Aerovia aerovia, IntervaloDeTempo periodo) {
        Set<Altitude> ocupadas = reservas.reservasDaAerovia(aerovia.getId(), inicios(periodo.slots())).stream()
                .map(ReservaAerovia::getAltitude)
                .collect(Collectors.toSet());
        return Altitude.todas().stream().filter(a -> !ocupadas.contains(a)).toList();
    }

    /** Vagas do aeroporto livres em TODOS os slots do período. */
    public List<Vaga> vagasDisponiveis(Aeroporto aeroporto, IntervaloDeTempo periodo) {
        Set<Integer> ocupadas = reservas.reservasDeVagasDoAeroporto(aeroporto.getCodigo(), inicios(periodo.slots())).stream()
                .map(r -> r.getVaga().getNumero())
                .collect(Collectors.toSet());
        return aeroporto.getVagas().stream().filter(v -> !ocupadas.contains(v.getNumero())).toList();
    }

    // ------------------------------------------------------------------ necessidades e conflitos do plano

    public NecessidadesDeRecursos necessidadesDe(PlanoDeVoo plano) {
        List<UsoDeAltitude> altitudes = new ArrayList<>();
        List<UsoDeVaga> vagas = new ArrayList<>();
        for (Trecho trecho : plano.getPercurso()) {
            altitudes.add(new UsoDeAltitude(trecho.getOrdem(), trecho.getAerovia(), trecho.getAltitude(),
                    trecho.usoDaAerovia().slots()));
            if (trecho.getAoChegar() instanceof Pouso pouso) {
                vagas.add(new UsoDeVaga(trecho.getOrdem(), pouso.getVaga(), pouso.periodoEmSolo(trecho.getChegada()).slots()));
            }
        }
        return new NecessidadesDeRecursos(altitudes, vagas);
    }

    /** Conflitos com reservas de OUTROS planos, considerando a ocupação no momento da consulta. */
    public List<Conflito> conflitos(PlanoDeVoo plano) {
        NecessidadesDeRecursos necessidades = necessidadesDe(plano);
        List<Conflito> conflitos = new ArrayList<>();

        for (UsoDeAltitude uso : necessidades.altitudes()) {
            List<ReservaAerovia> ocupantes = reservas.reservasDaAerovia(uso.aerovia().getId(), inicios(uso.slots())).stream()
                    .filter(r -> r.getAltitude().equals(uso.altitude()))
                    .filter(r -> !deMesmoPlano(r, plano))
                    .toList();
            if (!ocupantes.isEmpty()) {
                conflitos.add(new Conflito(uso.trecho(), Conflito.TipoRecurso.ALTITUDE,
                        uso.altitude().pes() + " pés da aerovia " + uso.aerovia().getId(),
                        slotsDe(ocupantes), planosDe(ocupantes)));
            }
        }

        for (UsoDeVaga uso : necessidades.vagas()) {
            List<ReservaVaga> ocupantes = reservas.reservasDeVagasDoAeroporto(uso.vaga().getAeroporto().getCodigo(), inicios(uso.slots())).stream()
                    .filter(r -> r.getVaga().getNumero() == uso.vaga().getNumero())
                    .filter(r -> !deMesmoPlano(r, plano))
                    .toList();
            if (!ocupantes.isEmpty()) {
                conflitos.add(new Conflito(uso.trecho(), Conflito.TipoRecurso.VAGA,
                        uso.vaga().getNumero() + " do aeroporto " + uso.vaga().getAeroporto().getCodigo(),
                        slotsDe(ocupantes), planosDe(ocupantes)));
            }
        }
        return conflitos;
    }

    public boolean estaDisponivel(PlanoDeVoo plano) {
        return conflitos(plano).isEmpty();
    }

    // ------------------------------------------------------------------ reserva e liberação

    /**
     * Efetiva as reservas de todos os recursos do plano. Um mesmo recurso/slot usado mais de
     * uma vez pelo próprio plano gera uma única reserva. Se outro plano reservar o mesmo
     * recurso concorrentemente, a restrição de unicidade do banco faz a gravação falhar e a
     * transação inteira (inclusive a mudança de situação do plano) é desfeita.
     */
    public List<Reserva> reservar(PlanoDeVoo plano) {
        NecessidadesDeRecursos necessidades = necessidadesDe(plano);
        Map<String, Reserva> porRecursoESlot = new LinkedHashMap<>();
        for (UsoDeAltitude uso : necessidades.altitudes()) {
            for (SlotHorario slot : uso.slots()) {
                String chave = "A|" + uso.aerovia().getId() + "|" + uso.altitude().pes() + "|" + slot.inicio();
                porRecursoESlot.putIfAbsent(chave, new ReservaAerovia(plano, slot, uso.aerovia(), uso.altitude()));
            }
        }
        for (UsoDeVaga uso : necessidades.vagas()) {
            for (SlotHorario slot : uso.slots()) {
                String chave = "V|" + uso.vaga().getAeroporto().getCodigo() + "|" + uso.vaga().getNumero() + "|" + slot.inicio();
                porRecursoESlot.putIfAbsent(chave, new ReservaVaga(plano, slot, uso.vaga()));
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

    // ------------------------------------------------------------------ auxiliares

    private static boolean deMesmoPlano(Reserva reserva, PlanoDeVoo plano) {
        return plano.getId() != null && plano.getId().equals(reserva.getPlano().getId());
    }

    private static List<LocalDateTime> inicios(List<SlotHorario> slots) {
        return slots.stream().map(SlotHorario::inicio).toList();
    }

    private static List<SlotHorario> slotsDe(List<? extends Reserva> ocupantes) {
        return new ArrayList<>(ocupantes.stream().map(Reserva::getSlot).collect(Collectors.toCollection(TreeSet::new)));
    }

    private static Set<Long> planosDe(List<? extends Reserva> ocupantes) {
        return ocupantes.stream().map(r -> r.getPlano().getId()).collect(Collectors.toSet());
    }
}
