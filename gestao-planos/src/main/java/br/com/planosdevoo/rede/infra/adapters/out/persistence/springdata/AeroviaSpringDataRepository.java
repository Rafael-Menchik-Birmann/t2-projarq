package br.com.planosdevoo.rede.infra.adapters.out.persistence.springdata;

import br.com.planosdevoo.rede.infra.adapters.out.persistence.entity.AeroviaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeroviaSpringDataRepository extends JpaRepository<AeroviaJpaEntity, String> {

    List<AeroviaJpaEntity> findAllByOrderById();

    List<AeroviaJpaEntity> findByOrigemOrderById(String origem);

    List<AeroviaJpaEntity> findByDestinoOrderById(String destino);

    List<AeroviaJpaEntity> findByOrigemAndDestinoOrderById(String origem, String destino);
}
