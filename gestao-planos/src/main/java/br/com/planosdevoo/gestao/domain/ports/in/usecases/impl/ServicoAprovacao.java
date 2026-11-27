package br.com.planosdevoo.gestao.domain.ports.in.usecases.impl;

import br.com.planosdevoo.gestao.domain.model.comum.PlanoInvalidoException;
import br.com.planosdevoo.gestao.domain.model.comum.RecursoNaoEncontradoException;
import br.com.planosdevoo.gestao.domain.model.eventos.AprovacaoEfetivada;
import br.com.planosdevoo.gestao.domain.model.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.gestao.domain.model.ocupacao.Reserva;
import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.validacao.ResultadoValidacao;
import br.com.planosdevoo.gestao.domain.model.validacao.ValidadorDePlano;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.AprovarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.CancelarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoAprovacao;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ResultadoCancelamento;
import br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao.ValidarPlanoUseCase;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.PublicadorDeAprovacoes;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.UnidadeDeTrabalho;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Validação, aprovação e cancelamento (UC17–UC19) — as operações que envolvem a ocupação de recursos.
 * <p>
 * <b>Aprovação integral</b>: tudo ocorre numa única {@link UnidadeDeTrabalho}: o plano é bloqueado,
 * revalidado com a ocupação vigente e com os dados atuais do cadastro da rede; se válido, todas as
 * reservas são gravadas, o plano passa a APROVADO e a intenção de comunicar a aprovação é registrada.
 * Qualquer exceção (regra violada, conflito concorrente, cadastro indisponível) desfaz a unidade:
 * nenhuma reserva permanece, o plano continua EM_EDICAO e nenhuma mensagem será enviada.
 */
public class ServicoAprovacao implements ValidarPlanoUseCase, AprovarPlanoUseCase, CancelarPlanoUseCase {

    private final RepositorioPlanos planos;
    private final ValidadorDePlano validador;
    private final ControleDeOcupacao controleDeOcupacao;
    private final PublicadorDeAprovacoes publicador;
    private final UnidadeDeTrabalho unidadeDeTrabalho;
    private final Clock relogio;

    public ServicoAprovacao(RepositorioPlanos planos, ValidadorDePlano validador, ControleDeOcupacao controleDeOcupacao,
                            PublicadorDeAprovacoes publicador, UnidadeDeTrabalho unidadeDeTrabalho, Clock relogio) {
        this.planos = planos;
        this.validador = validador;
        this.controleDeOcupacao = controleDeOcupacao;
        this.publicador = publicador;
        this.unidadeDeTrabalho = unidadeDeTrabalho;
        this.relogio = relogio;
    }

    /** Valida sem alterar o estado e sem reservar recursos. */
    @Override
    public ResultadoValidacao validar(Long planoId, String usuario) {
        return unidadeDeTrabalho.consultar(() -> {
            PlanoDeVoo plano = planos.porId(planoId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + planoId + " não encontrado."));
            plano.exigirCriador(usuario);
            plano.exigirEmEdicao("validar");
            return validador.validar(plano, agora());
        });
    }

    @Override
    public ResultadoAprovacao aprovar(Long planoId, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.exigirEmEdicao("aprovar");

            // 1) verifica novamente TODAS as regras, com a disponibilidade e o cadastro deste momento
            ResultadoValidacao resultado = validador.validar(plano, agora());
            if (!resultado.valido()) {
                throw new PlanoInvalidoException(resultado);
            }

            // 2) efetiva as reservas (a persistência recusa reservas concorrentes do mesmo recurso/slot)
            List<Reserva> reservas = controleDeOcupacao.reservar(plano);

            // 3) muda a situação e registra a intenção de comunicar a aprovação — tudo na mesma unidade
            plano.aprovar(Instant.now(relogio));
            PlanoDeVoo aprovado = planos.salvar(plano);
            publicador.registrar(AprovacaoEfetivada.de(aprovado));

            return new ResultadoAprovacao(aprovado, reservas.size(), resultado.recursosNecessarios());
        });
    }

    /** Cancela um plano aprovado cuja partida ainda não ocorreu; libera as reservas. O registro histórico permanece. */
    @Override
    public ResultadoCancelamento cancelar(Long planoId, String usuario) {
        return unidadeDeTrabalho.executar(() -> {
            PlanoDeVoo plano = planoParaAlteracao(planoId, usuario);
            plano.cancelar(agora());
            int liberadas = controleDeOcupacao.liberar(plano);
            return new ResultadoCancelamento(planos.salvar(plano), liberadas);
        });
    }

    private PlanoDeVoo planoParaAlteracao(Long planoId, String usuario) {
        PlanoDeVoo plano = planos.porIdParaAlteracao(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + planoId + " não encontrado."));
        plano.exigirCriador(usuario);
        return plano;
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }
}
