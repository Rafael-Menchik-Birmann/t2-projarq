package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC11 — remover trecho. */
public interface RemoverTrechoUseCase {

    PlanoDeVoo remover(Long planoId, int ordem, String usuario);
}
