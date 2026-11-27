package br.com.planosdevoo.gestao.domain.ports.in.usecases.impl;

import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;
import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.domain.model.planos.PassagemAeroporto;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.Pouso;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.model.planos.Sobrevoo;
import br.com.planosdevoo.gestao.domain.model.planos.Trecho;
import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDaAerovia;
import br.com.planosdevoo.gestao.domain.model.rede.DadosDoAeroporto;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AbandonarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AlterarDadosDoPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AlterarTrechoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.AoChegarCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.ConsultarPlanosUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.CriarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.DadosDoPlanoCommand;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.IncluirTrechoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.RemoverTrechoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.planos.TrechoCommand;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioFrota;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.util.List;
import java.util.Objects;

/**
 * Casos de uso de elaboração e consulta do plano (UC07–UC14). Nenhum deles reserva recursos.
 * Aeroportos, aerovias e vagas são obtidos exclusivamente pela porta {@link CadastroDaRede}.
 */
public class ServicoPlanos implements CriarPlanoUseCase, AlterarDadosDoPlanoUseCase, IncluirTrechoUseCase,
        AlterarTrechoUseCase, RemoverTrechoUseCase, AbandonarPlanoUseCase, ConsultarPlanosUseCase {

    private final RepositorioPlanos planos;
    private final RepositorioFrota frota;
    private final CadastroDaRede cadastroDaRede;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public ServicoPlanos(RepositorioPlanos planos, RepositorioFrota frota, CadastroDaRede cadastroDaRede,
                         UnidadeDeTrabalho unidadeDeTrabalho) {
        this.planos = planos;
        this.frota = frota;
        this.cadastroDaRede = cadastroDaRede;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    // ------------------------------------------------------------------ consultas

    @Override
    public PlanoDeVoo buscar(Long planoId) {
        return unidadeDeTrabalho.consultar(() -> plano(planoId));
    }

    @Override
    public List<PlanoDeVoo> listar(SituacaoPlano situacao) {
        return unidadeDeTrabalho.consultar(() -> situacao == null ? planos.todos() : planos.porSituacao(situacao));
    }

    // ------------------------------------------------------------------ elaboração

    @Override
    public PlanoDeVoo criar(DadosDoPlanoCommand comando, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = new PlanoDeVoo(usuario, piloto(comando.pilotoId()), aeronave(comando.aeronave()),
                    aeroporto(comando.origem()).codigo(), aeroporto(comando.destino()).codigo(), comando.partidaPrevista());
            return planos.salvar(plano);
        });
    }

    @Override
    public PlanoDeVoo alterar(Long planoId, DadosDoPlanoCommand comando, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.alterarDados(piloto(comando.pilotoId()), aeronave(comando.aeronave()),
                    aeroporto(comando.origem()).codigo(), aeroporto(comando.destino()).codigo(), comando.partidaPrevista());
            return planos.salvar(plano);
        });
    }

    @Override
    public PlanoDeVoo incluir(Long planoId, TrechoCommand comando, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.exigirEmEdicao("incluir trechos");
            plano.incluirTrecho(montarTrecho(comando));
            return planos.salvar(plano);
        });
    }

    @Override
    public PlanoDeVoo alterar(Long planoId, int ordem, TrechoCommand comando, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.exigirEmEdicao("alterar trechos");
            plano.alterarTrecho(ordem, montarTrecho(comando));
            return planos.salvar(plano);
        });
    }

    @Override
    public PlanoDeVoo remover(Long planoId, int ordem, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.removerTrecho(ordem);
            return planos.salvar(plano);
        });
    }

    @Override
    public PlanoDeVoo abandonar(Long planoId, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.abandonar();
            return planos.salvar(plano);
        });
    }

    // ------------------------------------------------------------------ auxiliares

    /** Monta o trecho com os dados da aerovia e da vaga obtidos do cadastro da rede. */
    private Trecho montarTrecho(TrechoCommand comando) {
        Objects.requireNonNull(comando.aoChegar(), "é obrigatório informar o que ocorre ao chegar");
        DadosDaAerovia aerovia = cadastroDaRede.aerovia(comando.aerovia())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + comando.aerovia() + " não encontrada no cadastro da rede."));
        return new Trecho(aerovia, Altitude.de(comando.altitudePes()), comando.entradaPrevista(),
                passagem(aerovia, comando.aoChegar()));
    }

    private PassagemAeroporto passagem(DadosDaAerovia aerovia, AoChegarCommand aoChegar) {
        return switch (aoChegar.tipo()) {
            case SOBREVOO -> {
                if (aoChegar.vaga() != null || aoChegar.permanenciaMin() != null) {
                    throw new RegraDeNegocioException("Sobrevoo não utiliza vaga nem possui tempo de permanência.");
                }
                yield new Sobrevoo();
            }
            case POUSO -> {
                if (aoChegar.vaga() == null || aoChegar.permanenciaMin() == null) {
                    throw new RegraDeNegocioException("Para POUSO informe a vaga pretendida e o tempo de permanência (min).");
                }
                DadosDoAeroporto destino = aeroporto(aerovia.destino());
                if (!destino.possuiVaga(aoChegar.vaga())) {
                    throw new RegraDeNegocioException("O aeroporto " + destino.codigo() + " não possui a vaga " + aoChegar.vaga() + ".");
                }
                yield new Pouso(destino.vaga(aoChegar.vaga()), aoChegar.permanenciaMin());
            }
        };
    }

    private PlanoDeVoo plano(Long id) {
        return planos.porId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
    }

    private PlanoDeVoo planoParaAlteracao(Long id, String usuario) {
        PlanoDeVoo plano = planos.porIdParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
        plano.exigirCriador(usuario);
        return plano;
    }

    private Piloto piloto(Long id) {
        return frota.piloto(id).orElseThrow(() -> new RecursoNaoEncontradoException("Piloto " + id + " não encontrado."));
    }

    private Aeronave aeronave(String prefixo) {
        return frota.aeronave(prefixo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + prefixo + " não encontrada."));
    }

    private DadosDoAeroporto aeroporto(String codigo) {
        return cadastroDaRede.aeroporto(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado no cadastro da rede."));
    }
}
