package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.planos.PlanoDeVoo;
import br.com.planosdevoo.dominio.planos.SituacaoPlano;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlanoJpaRepository extends JpaRepository<PlanoDeVoo, Long> {

    List<PlanoDeVoo> findAllByOrderById();

    List<PlanoDeVoo> findBySituacaoOrderById(SituacaoPlano situacao);

    /** SELECT ... FOR UPDATE: serializa operações concorrentes sobre o mesmo plano. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PlanoDeVoo p where p.id = :id")
    Optional<PlanoDeVoo> buscarComBloqueio(@Param("id") Long id);
}
