package br.com.planosdevoo.gestao.domain.ports.in.usecases.registro;

import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;

import java.util.List;

/** Diagnóstico das comunicações de aprovação (pendentes, publicadas, tentativas, último erro). */
public interface ConsultarPublicacoesUseCase {

    List<SituacaoDePublicacao> publicacoes();
}
