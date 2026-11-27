package br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PilotoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PilotoSpringDataRepository extends JpaRepository<PilotoJpaEntity, Long> {

    List<PilotoJpaEntity> findAllByOrderById();
}
