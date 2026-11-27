package br.com.planosdevoo.gestao.infra.adapters.out.persistence;

import br.com.planosdevoo.gestao.domain.model.planos.PlanoDeVoo;
import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioPlanos;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PlanoDeVooJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper.PlanoMapper;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.AeronaveSpringDataRepository;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.PilotoSpringDataRepository;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.PlanoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de saída: planos de voo. O agregado de domínio é mapeado para entidades JPA próprias;
 * o domínio nunca vê o ORM.
 */
@Component
public class RepositorioPlanosJpa implements RepositorioPlanos {

    private final PlanoSpringDataRepository planos;
    private final PilotoSpringDataRepository pilotos;
    private final AeronaveSpringDataRepository aeronaves;

    public RepositorioPlanosJpa(PlanoSpringDataRepository planos, PilotoSpringDataRepository pilotos,
                                AeronaveSpringDataRepository aeronaves) {
        this.planos = planos;
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
    }

    @Override
    public Optional<PlanoDeVoo> porId(Long id) {
        return planos.findById(id).map(PlanoMapper::paraDominio);
    }

    @Override
    public Optional<PlanoDeVoo> porIdParaAlteracao(Long id) {
        return planos.buscarComBloqueio(id).map(PlanoMapper::paraDominio);
    }

    @Override
    public List<PlanoDeVoo> todos() {
        return planos.findAllByOrderById().stream().map(PlanoMapper::paraDominio).toList();
    }

    @Override
    public List<PlanoDeVoo> porSituacao(SituacaoPlano situacao) {
        return planos.findBySituacaoOrderById(situacao).stream().map(PlanoMapper::paraDominio).toList();
    }

    @Override
    public PlanoDeVoo salvar(PlanoDeVoo plano) {
        PlanoDeVooJpaEntity entidade = plano.getId() == null
                ? new PlanoDeVooJpaEntity()
                : planos.findById(plano.getId())
                        .orElseThrow(() -> new IllegalStateException("Plano " + plano.getId() + " não existe para atualização."));
        PlanoMapper.copiar(plano, entidade,
                pilotos.getReferenceById(plano.getPiloto().getId()),
                aeronaves.getReferenceById(plano.getAeronave().getPrefixo()));
        return PlanoMapper.paraDominio(planos.saveAndFlush(entidade));
    }
}
