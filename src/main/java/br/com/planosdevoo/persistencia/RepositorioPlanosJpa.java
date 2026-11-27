package br.com.planosdevoo.persistencia;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.RepositorioPlanos;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
import br.com.planosdevoo.persistencia.jpa.PlanoJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador Spring Data JPA da porta {@link RepositorioPlanos}. */
@Repository
public class RepositorioPlanosJpa implements RepositorioPlanos {

    private final PlanoJpaRepository planos;

    public RepositorioPlanosJpa(PlanoJpaRepository planos) {
        this.planos = planos;
    }

    @Override
    public Optional<PlanoDeVoo> porId(Long id) {
        return planos.findById(id);
    }

    @Override
    public Optional<PlanoDeVoo> porIdParaAlteracao(Long id) {
        return planos.buscarComBloqueio(id);
    }

    @Override
    public List<PlanoDeVoo> todos() {
        return planos.findAllByOrderById();
    }

    @Override
    public List<PlanoDeVoo> porSituacao(SituacaoPlano situacao) {
        return planos.findBySituacaoOrderById(situacao);
    }

    /**
     * Plano novo: persiste. Plano existente: já está gerenciado pela transação corrente
     * (foi carregado por este repositório), então basta sincronizar — as alterações e os
     * trechos novos são gravados por dirty checking/cascata. Evita-se {@code merge}, que
     * criaria cópias dos trechos novos.
     */
    @Override
    public PlanoDeVoo salvar(PlanoDeVoo plano) {
        if (plano.getId() == null) {
            return planos.saveAndFlush(plano);
        }
        planos.flush();
        return plano;
    }
}
