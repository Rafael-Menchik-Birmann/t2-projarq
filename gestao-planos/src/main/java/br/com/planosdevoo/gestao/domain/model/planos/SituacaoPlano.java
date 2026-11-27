package br.com.planosdevoo.gestao.domain.model.planos;

/**
 * Ciclo de vida do plano:
 * EM_EDICAO → APROVADO → CANCELADO (somente antes da partida);
 * EM_EDICAO → ABANDONADO.
 */
public enum SituacaoPlano {
    EM_EDICAO,
    APROVADO,
    CANCELADO,
    ABANDONADO
}
