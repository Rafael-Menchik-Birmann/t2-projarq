package br.com.planosdevoo.rede.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.rede.infra.adapters.out.persistence.entity.AeroportoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeroportoSpringDataRepository extends JpaRepository<AeroportoJpaEntity, String> {

    List<AeroportoJpaEntity> findAllByOrderByCodigo();
}
