package br.com.planosdevoo.dominio;

import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.AeronaveCarga;
import br.com.planosdevoo.dominio.frota.AeronaveParticular;
import br.com.planosdevoo.dominio.frota.AeronavePassageiros;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.ocupacao.RepositorioReservas;
import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.ocupacao.ReservaAerovia;
import br.com.planosdevoo.dominio.ocupacao.ReservaVaga;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.Pouso;
import br.com.planosdevoo.dominio.planos.Sobrevoo;
import br.com.planosdevoo.dominio.planos.Trecho;
import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.validacao.ValidadorDePlano;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Malha aérea inicial, frota e serviços de domínio montados em memória, sem Spring e sem
 * banco — permite testar as regras do domínio isoladamente.
 */
public class Cenario {

    public static final LocalDate DIA = LocalDate.of(2027, 1, 15);
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 1, 12, 0);

    public final Aeroporto poa = new Aeroporto("POA", "Salgado Filho", 41);
    public final Aeroporto fln = new Aeroporto("FLN", "Hercílio Luz", 16);
    public final Aeroporto cwb = new Aeroporto("CWB", "Afonso Pena", 26);
    public final Aeroporto gru = new Aeroporto("GRU", "Guarulhos", 115);

    public final Map<String, Aerovia> aerovias = List.of(
            new Aerovia("R1", poa, fln, 363), new Aerovia("R2", poa, gru, 865),
            new Aerovia("R3", gru, poa, 865), new Aerovia("R4", fln, cwb, 245),
            new Aerovia("R5", cwb, fln, 245), new Aerovia("R6", cwb, gru, 360),
            new Aerovia("R7", gru, cwb, 360), new Aerovia("R8", fln, poa, 363)
    ).stream().collect(Collectors.toMap(Aerovia::getId, Function.identity()));

    public final Piloto piloto = new Piloto("Ana Souza");

    public final Aeronave jet = new AeronaveParticular("PP-JET", 780, 3600, "TAM Aviação Executiva");
    public final Aeronave lev = new AeronaveParticular("PT-LEV", 600, 900, "Líder Aviação");
    public final Aeronave goa = new AeronavePassageiros("PR-GOA", 840, 5400, "GOL", 186);
    public final Aeronave azu = new AeronavePassageiros("PR-AZU", 830, 4800, "Azul", 136);
    public final Aeronave ltm = new AeronaveCarga("PR-LTM", 850, 6000, "LATAM Cargo", 52);

    public final ReservasEmMemoria reservas = new ReservasEmMemoria();
    public final ControleDeOcupacao controle = new ControleDeOcupacao(reservas);
    public final ValidadorDePlano validador = new ValidadorDePlano(controle);

    private final AtomicLong proximoId = new AtomicLong(100);

    public Aerovia r(String id) {
        return aerovias.get(id);
    }

    public static LocalDateTime as(int hora, int minuto) {
        return DIA.atTime(LocalTime.of(hora, minuto));
    }

    public PlanoDeVoo plano(Aeronave aeronave, Aeroporto origem, Aeroporto destino, LocalDateTime partida) {
        PlanoDeVoo plano = new PlanoDeVoo(piloto, aeronave, origem, destino, partida);
        definirId(plano, proximoId.incrementAndGet());
        return plano;
    }

    public Trecho sobrevoo(String aerovia, int altitude, LocalDateTime entrada) {
        return new Trecho(r(aerovia), Altitude.de(altitude), entrada, new Sobrevoo());
    }

    public Trecho pouso(String aerovia, int altitude, LocalDateTime entrada, int vaga, int permanenciaMin) {
        Aerovia av = r(aerovia);
        return new Trecho(av, Altitude.de(altitude), entrada, new Pouso(av.getDestino().vaga(vaga).orElseThrow(), permanenciaMin));
    }

    /** Aprova o plano "à força" (sem validar), registrando suas reservas — simula um plano já existente na base. */
    public PlanoDeVoo aprovado(PlanoDeVoo plano) {
        controle.reservar(plano);
        plano.aprovar();
        return plano;
    }

    public static void definirId(Object entidade, Long id) {
        try {
            Field f = entidade.getClass().getDeclaredField("id");
            f.setAccessible(true);
            f.set(entidade, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Implementação em memória da porta de reservas, com a mesma regra de unicidade do banco. */
    public static class ReservasEmMemoria implements RepositorioReservas {

        public final List<Reserva> todas = new ArrayList<>();

        @Override
        public List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> slots) {
            return todas.stream().filter(r -> r instanceof ReservaAerovia).map(r -> (ReservaAerovia) r)
                    .filter(r -> r.getAerovia().getId().equals(aeroviaId) && slots.contains(r.getSlot().inicio()))
                    .toList();
        }

        @Override
        public List<ReservaVaga> reservasDeVagasDoAeroporto(String codigo, Collection<LocalDateTime> slots) {
            return todas.stream().filter(r -> r instanceof ReservaVaga).map(r -> (ReservaVaga) r)
                    .filter(r -> r.getVaga().getAeroporto().getCodigo().equals(codigo) && slots.contains(r.getSlot().inicio()))
                    .toList();
        }

        @Override
        public List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim) {
            return todas.stream().filter(r -> !r.getSlot().inicio().isBefore(inicio) && r.getSlot().inicio().isBefore(fim)).toList();
        }

        @Override
        public List<Reserva> reservasDoPlano(Long planoId) {
            return todas.stream().filter(r -> r.getPlano().getId().equals(planoId)).toList();
        }

        @Override
        public void salvarTodas(List<? extends Reserva> novas) {
            for (Reserva nova : novas) {
                if (todas.stream().anyMatch(r -> chave(r).equals(chave(nova)))) {
                    throw new IllegalStateException("violação de unicidade: " + chave(nova));
                }
            }
            todas.addAll(novas);
        }

        @Override
        public int removerDoPlano(Long planoId) {
            List<Reserva> doPlano = reservasDoPlano(planoId);
            todas.removeAll(doPlano);
            return doPlano.size();
        }

        private static String chave(Reserva r) {
            if (r instanceof ReservaAerovia a) {
                return "A|" + a.getAerovia().getId() + "|" + a.getAltitude().pes() + "|" + r.getSlot().inicio();
            }
            ReservaVaga v = (ReservaVaga) r;
            return "V|" + v.getVaga() + "|" + r.getSlot().inicio();
        }
    }
}
