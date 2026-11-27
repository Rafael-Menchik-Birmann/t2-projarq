package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.frota.Piloto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PilotoJpaRepository extends JpaRepository<Piloto, Long> {

    List<Piloto> findAllByOrderById();
}
