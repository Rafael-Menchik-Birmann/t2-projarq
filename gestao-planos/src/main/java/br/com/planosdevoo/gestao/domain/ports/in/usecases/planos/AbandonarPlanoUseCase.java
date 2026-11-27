package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC12 — abandonar plano em edição. */
public interface AbandonarPlanoUseCase {

    PlanoDeVoo abandonar(Long planoId, String usuario);
}
