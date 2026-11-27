package br.com.planosdevoo.gestao.domain.ports.in.usecases.impl;

import br.com.planosdevoo.gestao.domain.model.comum.OperacaoNaoPermitidaException;
import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.ConsultarPublicacoesUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.PublicarAprovacoesExistentesUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.registro.ReenviarAprovacaoUseCase;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.util.ArrayList;
import java.util.List;

/**
 * Casos de uso de apoio à comunicação das aprovações com o serviço de registro.
 * A comunicação de uma aprovação NOVA é registrada pelo próprio {@link ServicoAprovacao}; aqui ficam a
 * recuperação dos planos já aprovados (carga inicial), o reenvio e o diagnóstico.
 */
public class ServicoPublicacaoDeAprovacoes
        implements PublicarAprovacoesExistentesUseCase, ReenviarAprovacaoUseCase, ConsultarPublicacoesUseCase {

    private final RepositorioPlanos planos;
    private final PublicadorDeAprovacoes publicador;
    private final UnidadeDeTrabalho unidadeDeTrabalho;

    public ServicoPublicacaoDeAprovacoes(RepositorioPlanos planos, PublicadorDeAprovacoes publicador,
                                         UnidadeDeTrabalho unidadeDeTrabalho) {
        this.planos = planos;
        this.publicador = publicador;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
    }

    @Override
    public int publicarAprovacoesExistentes() {
        return unidadeDeTrabalho.executar(() -> {
            List<PlanoDeVoo> aprovados = new ArrayList<>(planos.porSituacao(SituacaoPlano.APROVADO));
            aprovados.addAll(planos.porSituacao(SituacaoPlano.CANCELADO));
            aprovados.forEach(p -> publicador.registrar(AprovacaoEfetivada.de(p)));
            return aprovados.size();
        });
    }

    @Override
    public SituacaoDePublicacao reenviar(Long planoId) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planos.porId(planoId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + planoId + " não encontrado."));
            if (plano.getSituacao() != SituacaoPlano.APROVADO && plano.getSituacao() != SituacaoPlano.CANCELADO) {
                throw new OperacaoNaoPermitidaException("O plano " + planoId + " nunca foi aprovado (situação "
                        + plano.getSituacao() + "): não há aprovação para reenviar.");
            }
            AprovacaoEfetivada evento = AprovacaoEfetivada.de(plano);
            publicador.solicitarReenvio(evento);
            return publicador.situacoes().stream().filter(s -> s.eventoId().equals(evento.eventoId())).findFirst()
                    .orElseThrow();
        });
    }

    @Override
    public List<SituacaoDePublicacao> publicacoes() {
        return unidadeDeTrabalho.consultar(publicador::situacoes);
    }
}
