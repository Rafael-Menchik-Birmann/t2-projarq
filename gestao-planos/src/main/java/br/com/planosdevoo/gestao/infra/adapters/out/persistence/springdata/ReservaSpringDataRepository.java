package br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.ReservaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReservaSpringDataRepository extends JpaRepository<ReservaJpaEntity, Long> {

    List<ReservaJpaEntity> findByTipoAndAeroviaIdAndSlotInicioIn(String tipo, String aeroviaId, Collection<LocalDateTime> slots);

    List<ReservaJpaEntity> findByTipoAndVagaAeroportoAndSlotInicioIn(String tipo, String vagaAeroporto, Collection<LocalDateTime> slots);

    @Query("select r from ReservaJpaEntity r where r.slotInicio >= :inicio and r.slotInicio < :fim order by r.slotInicio, r.id")
    List<ReservaJpaEntity> comSlotEntre(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    List<ReservaJpaEntity> findByPlanoIdOrderBySlotInicioAscIdAsc(Long planoId);

    @Modifying(flushAutomatically = true)
    @Query("delete from ReservaJpaEntity r where r.planoId = :plano")
    int removerDoPlano(@Param("plano") Long planoId);
}
