package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC10 — alterar trecho. */
public interface AlterarTrechoUseCase {

    PlanoDeVoo alterar(Long planoId, int ordem, TrechoCommand comando, String usuario);
}
