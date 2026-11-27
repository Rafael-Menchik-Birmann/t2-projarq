package br.com.planosdevoo.registro.infra.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroSpringDataRepository extends JpaRepository<RegistroJpaEntity, Long> {

    boolean existsByEventoId(UUID eventoId);

    boolean existsByPlanoId(Long planoId);

    Optional<RegistroJpaEntity> findByPlanoId(Long planoId);

    List<RegistroJpaEntity> findAllByOrderByPlanoIdAsc();
}
