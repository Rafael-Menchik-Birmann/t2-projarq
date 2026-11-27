package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC08 — alterar dados do plano. */
public interface AlterarDadosDoPlanoUseCase {

    PlanoDeVoo alterar(Long planoId, DadosDoPlanoCommand comando, String usuario);
}
