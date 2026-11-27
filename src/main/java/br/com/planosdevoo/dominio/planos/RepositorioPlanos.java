package br.com.planosdevoo.dominio.planos;

import java.util.List;
import java.util.Optional;

/** Porta de persistência dos planos de voo (agregado PlanoDeVoo + trechos). */
public interface RepositorioPlanos {

    Optional<PlanoDeVoo> porId(Long id);

    /**
     * Carrega o plano bloqueando-o para alteração até o fim da transação
     * (serializa operações concorrentes sobre o mesmo plano, como aprovar e editar).
     */
    Optional<PlanoDeVoo> porIdParaAlteracao(Long id);

    List<PlanoDeVoo> todos();

    List<PlanoDeVoo> porSituacao(SituacaoPlano situacao);

    /** Grava um plano novo ou sincroniza com o banco as alterações de um plano já carregado. */
    PlanoDeVoo salvar(PlanoDeVoo plano);
}
