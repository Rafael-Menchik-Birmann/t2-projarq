package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;

import java.util.List;
import java.util.Optional;

/** Porta de saída: persistência dos planos de voo (agregado PlanoDeVoo + trechos). */
public interface RepositorioPlanos {

    Optional<PlanoDeVoo> porId(Long id);

    /** Carrega o plano bloqueando-o até o fim da unidade de trabalho (serializa operações sobre o mesmo plano). */
    Optional<PlanoDeVoo> porIdParaAlteracao(Long id);

    List<PlanoDeVoo> todos();

    List<PlanoDeVoo> porSituacao(SituacaoPlano situacao);

    /** Grava um plano novo (atribuindo o identificador) ou as alterações de um existente; devolve o plano gravado. */
    PlanoDeVoo salvar(PlanoDeVoo plano);
}
