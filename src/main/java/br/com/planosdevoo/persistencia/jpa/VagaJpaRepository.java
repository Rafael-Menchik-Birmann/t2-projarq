package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.rede.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VagaJpaRepository extends JpaRepository<Vaga, Long> {

    Optional<Vaga> findByAeroportoCodigoAndNumero(String codigoAeroporto, int numero);

    List<Vaga> findByAeroportoCodigoOrderByNumero(String codigoAeroporto);
}
