package br.com.planosdevoo.aplicacao;

import br.com.planosdevoo.aplicacao.dto.AprovacaoDTO;
import br.com.planosdevoo.aplicacao.dto.CancelamentoDTO;
import br.com.planosdevoo.aplicacao.dto.Conversor;
import br.com.planosdevoo.aplicacao.dto.ValidacaoDTO;
import br.com.planosdevoo.dominio.ocupacao.ControleDeOcupacao;
import br.com.planosdevoo.dominio.ocupacao.Reserva;
import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.RepositorioPlanos;
import br.com.planosdevoo.dominio.validacao.ResultadoValidacao;
import br.com.planosdevoo.dominio.validacao.ValidadorDePlano;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Orquestra validação, aprovação e cancelamento — as operações que envolvem a ocupação
 * de recursos.
 * <p>
 * <b>Aprovação integral</b>: tudo acontece em UMA transação. O plano é bloqueado, revalidado
 * com a ocupação vigente e, se válido, todas as reservas são gravadas e o plano passa a
 * APROVADO. Qualquer falha (regra violada ou conflito detectado pelas restrições de unicidade
 * do banco, inclusive por aprovação concorrente) lança exceção, a transação é desfeita e
 * nenhuma reserva da tentativa permanece — o plano continua EM_EDICAO.
 */
@Service
public class ServicoAprovacao {

    private final RepositorioPlanos planos;
    private final ValidadorDePlano validador;
    private final ControleDeOcupacao controleDeOcupacao;
    private final Clock relogio;

    public ServicoAprovacao(RepositorioPlanos planos, ValidadorDePlano validador,
                            ControleDeOcupacao controleDeOcupacao, Clock relogio) {
        this.planos = planos;
        this.validador = validador;
        this.controleDeOcupacao = controleDeOcupacao;
        this.relogio = relogio;
    }

    /** Valida sem alterar o estado e sem reservar recursos. */
    @Transactional(readOnly = true)
    public ValidacaoDTO validar(Long id) {
        PlanoDeVoo plano = planos.porId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
        plano.exigirEmEdicao("validar");
        return Conversor.validacao(validador.validar(plano, agora()));
    }

    @Transactional
    public AprovacaoDTO aprovar(Long id) {
        PlanoDeVoo plano = planos.porIdParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
        plano.exigirEmEdicao("aprovar");

        // 1) verifica novamente TODAS as regras, com a disponibilidade deste momento
        ResultadoValidacao resultado = validador.validar(plano, agora());
        if (!resultado.valido()) {
            throw new PlanoInvalidoException(Conversor.validacao(resultado));
        }

        // 2) efetiva as reservas; a unicidade no banco garante a exclusividade mesmo sob concorrência
        List<Reserva> reservas;
        try {
            reservas = controleDeOcupacao.reservar(plano);
        } catch (DataIntegrityViolationException e) {
            throw new ConflitoDeReservaException("Um recurso necessário ao plano " + id
                    + " foi reservado por outro plano durante a aprovação. Nenhuma reserva foi efetivada; "
                    + "o plano continua EM_EDICAO. Valide novamente e ajuste o percurso.", e);
        }

        // 3) muda a situação — só é confirmada junto com as reservas (commit único)
        plano.aprovar();
        planos.salvar(plano);
        return new AprovacaoDTO(Conversor.plano(plano, agora()), reservas.size(),
                Conversor.recursos(resultado.recursosNecessarios()));
    }

    /** Cancela um plano aprovado cuja partida ainda não ocorreu, liberando suas reservas. */
    @Transactional
    public CancelamentoDTO cancelar(Long id) {
        PlanoDeVoo plano = planos.porIdParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + id + " não encontrado."));
        plano.cancelar(agora());
        int liberadas = controleDeOcupacao.liberar(plano);
        planos.salvar(plano);
        return new CancelamentoDTO(Conversor.plano(plano, agora()), liberadas);
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }
}
