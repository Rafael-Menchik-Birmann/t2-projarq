package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;

/** UC09 — incluir trecho no fim do percurso. */
public interface IncluirTrechoUseCase {

    PlanoDeVoo incluir(Long planoId, TrechoCommand comando, String usuario);
}
