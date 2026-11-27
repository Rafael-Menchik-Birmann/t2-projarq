package br.com.planosdevoo.gestao.domain.ports.in.usecases.impl;

import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.ocupacao.OcupacaoDoDia;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.AltitudesDisponiveis;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ConsultarDisponibilidadeUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.VagasDisponiveis;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioReservas;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Consultas de disponibilidade (UC15, UC16) e panorama do dia. Combina a EXISTÊNCIA dos recursos
 * (cadastro da rede) com a OCUPAÇÃO deles (reservas da gestão). Nada é reservado.
 */
public class ServicoOcupacao implements ConsultarDisponibilidadeUseCase {

    private final ControleDeOcupacao controleDeOcupacao;
    private final CadastroDaRede cadastroDaRede;
    private final RepositorioReservas reservas;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public ServicoOcupacao(ControleDeOcupacao controleDeOcupacao, CadastroDaRede cadastroDaRede,
                           RepositorioReservas reservas, UnidadeDeTrabalho unidadeDeTrabalho) {
        this.controleDeOcupacao = controleDeOcupacao;
        this.cadastroDaRede = cadastroDaRede;
        this.reservas = reservas;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    @Override
    public AltitudesDisponiveis altitudes(String aerovia, LocalDateTime inicio, LocalDateTime fim) {
        IntervaloDeTempo periodo = new IntervaloDeTempo(inicio, fim);
        DadosDaAerovia dados = cadastroDaRede.aerovia(aerovia)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + aerovia + " não encontrada no cadastro da rede."));
        List<Altitude> livres = unidadeDeTrabalho.consultar(() -> controleDeOcupacao.altitudesDisponiveis(dados.id(), periodo));
        Set<Altitude> livresSet = Set.copyOf(livres);
        return new AltitudesDisponiveis(dados, periodo, livres,
                Altitude.todas().stream().filter(a -> !livresSet.contains(a)).toList());
    }

    @Override
    public VagasDisponiveis vagas(String aeroporto, LocalDateTime inicio, LocalDateTime fim) {
        IntervaloDeTempo periodo = new IntervaloDeTempo(inicio, fim);
        DadosDoAeroporto dados = cadastroDaRede.aeroporto(aeroporto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + aeroporto + " não encontrado no cadastro da rede."));
        List<Integer> livres = unidadeDeTrabalho.consultar(() -> controleDeOcupacao.vagasDisponiveis(dados, periodo));
        Set<Integer> livresSet = Set.copyOf(livres);
        return new VagasDisponiveis(dados, periodo, livres,
                dados.vagas().stream().filter(n -> !livresSet.contains(n)).toList());
    }

    @Override
    public OcupacaoDoDia ocupacaoDoDia(LocalDate data) {
        List<DadosDaAerovia> aerovias = cadastroDaRede.aerovias();
        List<DadosDoAeroporto> aeroportos = cadastroDaRede.aeroportos();
        return unidadeDeTrabalho.consultar(() -> OcupacaoDoDia.montar(data, aerovias, aeroportos,
                reservas.reservasEntre(data.atStartOfDay(), data.plusDays(1).atStartOfDay())));
    }
}
