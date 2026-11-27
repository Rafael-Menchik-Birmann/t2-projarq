package br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.gestao.domain.model.planos.SituacaoPlano;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PlanoDeVooJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlanoSpringDataRepository extends JpaRepository<PlanoDeVooJpaEntity, Long> {

    List<PlanoDeVooJpaEntity> findAllByOrderById();

    List<PlanoDeVooJpaEntity> findBySituacaoOrderById(SituacaoPlano situacao);

    List<PlanoDeVooJpaEntity> findBySituacaoInOrderById(List<SituacaoPlano> situacoes);

    /** SELECT ... FOR UPDATE: serializa operações concorrentes sobre o mesmo plano. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PlanoDeVooJpaEntity p where p.id = :id")
    Optional<PlanoDeVooJpaEntity> buscarComBloqueio(@Param("id") Long id);
}
