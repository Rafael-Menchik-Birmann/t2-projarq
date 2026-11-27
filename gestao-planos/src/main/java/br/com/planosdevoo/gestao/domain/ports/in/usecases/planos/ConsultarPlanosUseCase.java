package br.com.planosdevoo.gestao.domain.ports.in.usecases.planos;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;

import java.util.List;

/** UC13/14 — consultar planos por identificador e por situação (qualquer usuário autenticado). */
public interface ConsultarPlanosUseCase {

    PlanoDeVoo buscar(Long planoId);

    /** @param situacao filtro opcional ({@code null} = todas) */
    List<PlanoDeVoo> listar(SituacaoPlano situacao);
}
