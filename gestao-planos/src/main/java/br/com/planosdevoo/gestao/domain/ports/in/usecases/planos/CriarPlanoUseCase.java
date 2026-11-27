package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC07 — criar plano de voo (nasce EM_EDICAO, pertencente ao usuário). */
public interface CriarPlanoUseCase {

    PlanoDeVoo criar(DadosDoPlanoCommand comando, String usuario);
}
