package br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.AeronaveJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeronaveSpringDataRepository extends JpaRepository<AeronaveJpaEntity, String> {

    List<AeronaveJpaEntity> findAllByOrderByPrefixo();
}
