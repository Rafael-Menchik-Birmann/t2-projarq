package br.com.planosdevoo.gestao;

import br.com.planosdevoo.gestao.domain.model.comum.CadastroIndisponivelException;
import br.com.planosdevoo.gestao.domain.model.comum.ConflitoDeReservaException;
import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;
import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveCarga;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveParticular;
import br.com.planosdevoo.gestao.domain.model.frota.AeronavePassageiros;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaAerovia;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ReservaVaga;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.model.planos.Sobrevoo;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.validacao.ValidadorDePlano;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoAprovacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoOcupacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.impl.ServicoPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioFrota;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Monta o domínio da gestão com TODAS as portas de saída substituídas por implementações em memória
 * (stubs): nenhum banco, nenhum Spring, nenhum HTTP. Usado pelos testes de domínio e de casos de uso.
 */
public class Cenario {

    public static final LocalDate DIA = LocalDate.of(2027, 1, 15);
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 1, 12, 0);
    public static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    public final CadastroEmMemoria cadastro = new CadastroEmMemoria();
    public final ReservasEmMemoria reservas = new ReservasEmMemoria();
    public final PlanosEmMemoria planos = new PlanosEmMemoria();
    public final FrotaEmMemoria frota = new FrotaEmMemoria();
    public final PublicadorEmMemoria publicador = new PublicadorEmMemoria();
    public final UnidadeDeTrabalhoEmMemoria unidadeDeTrabalho = new UnidadeDeTrabalhoEmMemoria(reservas, publicador);
    public final Clock relogio = Clock.fixed(AGORA.atZone(ZONA).toInstant(), ZONA);

    public final ControleDeOcupacao controle = new ControleDeOcupacao(reservas);
    public final ValidadorDePlano validador = new ValidadorDePlano(controle, cadastro);
    public final ServicoPlanos servicoPlanos = new ServicoPlanos(planos, frota, cadastro, unidadeDeTrabalho);
    public final ServicoOcupacao servicoOcupacao = new ServicoOcupacao(controle, cadastro, reservas, unidadeDeTrabalho);
    public final ServicoAprovacao servicoAprovacao = new ServicoAprovacao(planos, validador, controle, publicador,
            unidadeDeTrabalho, relogio);

    public final Piloto piloto = frota.salvar(new Piloto("Ana Souza"));
    public final Aeronave jet = frota.salvar(new AeronaveParticular("PP-JET", 780, 3600, "TAM Aviação Executiva"));
    public final Aeronave lev = frota.salvar(new AeronaveParticular("PT-LEV", 600, 900, "Líder Aviação"));
    public final Aeronave goa = frota.salvar(new AeronavePassageiros("PR-GOA", 840, 5400, "GOL", 186));
    public final Aeronave azu = frota.salvar(new AeronavePassageiros("PR-AZU", 830, 4800, "Azul", 136));
    public final Aeronave ltm = frota.salvar(new AeronaveCarga("PR-LTM", 850, 6000, "LATAM Cargo", 52));

    public static LocalDateTime as(int hora, int minuto) {
        return DIA.atTime(LocalTime.of(hora, minuto));
    }

    public DadosDaAerovia r(String id) {
        return cadastro.aerovia(id).orElseThrow();
    }

    /** Novo plano EM_EDICAO do usuário "ana", já persistido (com id). */
    public PlanoDeVoo plano(Aeronave aeronave, String origem, String destino, LocalDateTime partida) {
        return planos.salvar(new PlanoDeVoo("ana", piloto, aeronave, origem, destino, partida));
    }

    public Trecho sobrevoo(String aerovia, int altitude, LocalDateTime entrada) {
        return new Trecho(r(aerovia), Altitude.de(altitude), entrada, new Sobrevoo());
    }

    public Trecho pouso(String aerovia, int altitude, LocalDateTime entrada, int vaga, int permanenciaMin) {
        DadosDaAerovia av = r(aerovia);
        return new Trecho(av, Altitude.de(altitude), entrada,
                new Pouso(cadastro.aeroporto(av.destino()).orElseThrow().vaga(vaga), permanenciaMin));
    }

    /** Simula um plano já aprovado na base: grava suas reservas e o marca APROVADO. */
    public PlanoDeVoo aprovado(PlanoDeVoo plano) {
        controle.reservar(plano);
        plano.aprovar(AGORA.atZone(ZONA).toInstant());
        return plano;
    }

    // ================================================================== stubs das portas de saída

    /** Cadastro da rede com a malha inicial; pode ser "desligado" para simular indisponibilidade. */
    public static class CadastroEmMemoria implements CadastroDaRede {
        public final Map<String, DadosDoAeroporto> aeroportos = new LinkedHashMap<>();
        public final Map<String, DadosDaAerovia> aerovias = new LinkedHashMap<>();
        public boolean indisponivel;
        public int consultas;

        public CadastroEmMemoria() {
            aeroporto("POA", 41);
            aeroporto("FLN", 16);
            aeroporto("CWB", 26);
            aeroporto("GRU", 115);
            for (Object[] a : new Object[][]{{"R1", "POA", "FLN", 363}, {"R2", "POA", "GRU", 865}, {"R3", "GRU", "POA", 865},
                    {"R4", "FLN", "CWB", 245}, {"R5", "CWB", "FLN", 245}, {"R6", "CWB", "GRU", 360},
                    {"R7", "GRU", "CWB", 360}, {"R8", "FLN", "POA", 363}}) {
                aerovias.put((String) a[0], new DadosDaAerovia((String) a[0], (String) a[1], (String) a[2], (Integer) a[3]));
            }
        }

        private void aeroporto(String codigo, int vagas) {
            aeroportos.put(codigo, new DadosDoAeroporto(codigo, codigo, IntStream.rangeClosed(1, vagas).boxed().toList()));
        }

        private void verificar() {
            consultas++;
            if (indisponivel) {
                throw new CadastroIndisponivelException("Cadastro da rede indisponível (simulado).");
            }
        }

        @Override
        public Optional<DadosDoAeroporto> aeroporto(String codigo) {
            verificar();
            return Optional.ofNullable(aeroportos.get(codigo));
        }

        @Override
        public Optional<DadosDaAerovia> aerovia(String id) {
            verificar();
            return Optional.ofNullable(aerovias.get(id));
        }

        @Override
        public List<DadosDoAeroporto> aeroportos() {
            verificar();
            return List.copyOf(aeroportos.values());
        }

        @Override
        public List<DadosDaAerovia> aerovias() {
            verificar();
            return List.copyOf(aerovias.values());
        }
    }

    /** Reservas em memória, com a MESMA regra de unicidade dos índices do banco. */
    public static class ReservasEmMemoria implements RepositorioReservas {
        public final List<Reserva> todas = new ArrayList<>();
        /** Executado no início de salvarTodas: simula outro plano reservando "ao mesmo tempo". */
        public Runnable aoSalvar;

        @Override
        public List<ReservaAerovia> reservasDaAerovia(String aeroviaId, Collection<LocalDateTime> slots) {
            return todas.stream().filter(r -> r instanceof ReservaAerovia).map(r -> (ReservaAerovia) r)
                    .filter(r -> r.aeroviaId().equals(aeroviaId) && slots.contains(r.slot().inicio())).toList();
        }

        @Override
        public List<ReservaVaga> reservasDeVagasDoAeroporto(String codigo, Collection<LocalDateTime> slots) {
            return todas.stream().filter(r -> r instanceof ReservaVaga).map(r -> (ReservaVaga) r)
                    .filter(r -> r.vaga().aeroporto().equals(codigo) && slots.contains(r.slot().inicio())).toList();
        }

        @Override
        public List<Reserva> reservasEntre(LocalDateTime inicio, LocalDateTime fim) {
            return todas.stream().filter(r -> !r.slot().inicio().isBefore(inicio) && r.slot().inicio().isBefore(fim)).toList();
        }

        @Override
        public List<Reserva> reservasDoPlano(Long planoId) {
            return todas.stream().filter(r -> r.planoId().equals(planoId)).toList();
        }

        @Override
        public void salvarTodas(List<? extends Reserva> novas) {
            if (aoSalvar != null) {
                Runnable acao = aoSalvar;
                aoSalvar = null;
                acao.run();
            }
            Set<String> existentes = new HashSet<>(todas.stream().map(ReservasEmMemoria::chave).toList());
            for (Reserva nova : novas) {
                if (!existentes.add(chave(nova))) {
                    throw new ConflitoDeReservaException("violação de unicidade: " + chave(nova));
                }
                todas.add(nova);   // grava uma a uma: uma falha no meio deixa reservas PARCIAIS até o rollback
            }
        }

        @Override
        public int removerDoPlano(Long planoId) {
            List<Reserva> doPlano = reservasDoPlano(planoId);
            todas.removeAll(doPlano);
            return doPlano.size();
        }

        static String chave(Reserva r) {
            return switch (r) {
                case ReservaAerovia a -> "A|" + a.aeroviaId() + "|" + a.altitude().pes() + "|" + r.slot().inicio();
                case ReservaVaga v -> "V|" + v.vaga() + "|" + r.slot().inicio();
            };
        }
    }

    public static class PlanosEmMemoria implements RepositorioPlanos {
        private final Map<Long, PlanoDeVoo> planos = new LinkedHashMap<>();
        private final AtomicLong sequencia = new AtomicLong(100);

        @Override
        public Optional<PlanoDeVoo> porId(Long id) {
            return Optional.ofNullable(planos.get(id));
        }

        @Override
        public Optional<PlanoDeVoo> porIdParaAlteracao(Long id) {
            return porId(id);
        }

        @Override
        public List<PlanoDeVoo> todos() {
            return List.copyOf(planos.values());
        }

        @Override
        public List<PlanoDeVoo> porSituacao(SituacaoPlano situacao) {
            return planos.values().stream().filter(p -> p.getSituacao() == situacao).toList();
        }

        @Override
        public PlanoDeVoo salvar(PlanoDeVoo plano) {
            if (plano.getId() == null) {
                PlanoDeVoo comId = PlanoDeVoo.reconstituir(sequencia.incrementAndGet(), plano.getCriador(), plano.getPiloto(),
                        plano.getAeronave(), plano.getOrigem(), plano.getDestino(), plano.getPartidaPrevista(),
                        plano.getSituacao(), plano.getAprovadoEm(), new ArrayList<>(plano.getPercurso()));
                planos.put(comId.getId(), comId);
                return comId;
            }
            planos.put(plano.getId(), plano);
            return plano;
        }
    }

    public static class FrotaEmMemoria implements RepositorioFrota {
        private final Map<Long, Piloto> pilotos = new LinkedHashMap<>();
        private final Map<String, Aeronave> aeronaves = new LinkedHashMap<>();

        @Override
        public List<Piloto> pilotos() {
            return List.copyOf(pilotos.values());
        }

        @Override
        public Optional<Piloto> piloto(Long id) {
            return Optional.ofNullable(pilotos.get(id));
        }

        @Override
        public Piloto salvar(Piloto piloto) {
            Piloto comId = new Piloto((long) pilotos.size() + 1, piloto.getNome());
            pilotos.put(comId.getId(), comId);
            return comId;
        }

        @Override
        public List<Aeronave> aeronaves() {
            return List.copyOf(aeronaves.values());
        }

        @Override
        public Optional<Aeronave> aeronave(String prefixo) {
            return Optional.ofNullable(aeronaves.get(prefixo));
        }

        @Override
        public boolean existeAeronave(String prefixo) {
            return aeronaves.containsKey(prefixo);
        }

        @Override
        public Aeronave salvar(Aeronave aeronave) {
            aeronaves.put(aeronave.getPrefixo(), aeronave);
            return aeronave;
        }
    }

    public static class PublicadorEmMemoria implements PublicadorDeAprovacoes {
        public final List<AprovacaoEfetivada> registrados = new ArrayList<>();
        public final Map<UUID, Integer> reenvios = new HashMap<>();

        @Override
        public void registrar(AprovacaoEfetivada evento) {
            if (registrados.stream().noneMatch(e -> e.eventoId().equals(evento.eventoId()))) {
                registrados.add(evento);
            }
        }

        @Override
        public void solicitarReenvio(AprovacaoEfetivada evento) {
            registrar(evento);
            reenvios.merge(evento.eventoId(), 1, Integer::sum);
        }

        @Override
        public List<SituacaoDePublicacao> situacoes() {
            return registrados.stream().map(e -> new SituacaoDePublicacao(e.eventoId(), e.planoId(),
                    SituacaoDePublicacao.Estado.PENDENTE, 0, null, e.aprovadoEm(), null,
                    reenvios.getOrDefault(e.eventoId(), 0))).toList();
        }
    }

    /**
     * Unidade de trabalho em memória que imita o rollback: se a operação lança exceção, as reservas e os
     * eventos registrados voltam ao estado anterior (como faria a transação do banco).
     */
    public static class UnidadeDeTrabalhoEmMemoria implements UnidadeDeTrabalho {
        private final ReservasEmMemoria reservas;
        private final PublicadorEmMemoria publicador;
        public int confirmadas;
        public int desfeitas;

        public UnidadeDeTrabalhoEmMemoria(ReservasEmMemoria reservas, PublicadorEmMemoria publicador) {
            this.reservas = reservas;
            this.publicador = publicador;
        }

        @Override
        public <T> T executar(Supplier<T> operacao) {
            List<Reserva> reservasAntes = new ArrayList<>(reservas.todas);
            List<AprovacaoEfetivada> eventosAntes = new ArrayList<>(publicador.registrados);
            try {
                T resultado = operacao.get();
                confirmadas++;
                return resultado;
            } catch (RuntimeException e) {
                reservas.todas.clear();
                reservas.todas.addAll(reservasAntes);
                publicador.registrados.clear();
                publicador.registrados.addAll(eventosAntes);
                desfeitas++;
                throw e;
            }
        }

        @Override
        public <T> T consultar(Supplier<T> consulta) {
            return consulta.get();
        }
    }
}
