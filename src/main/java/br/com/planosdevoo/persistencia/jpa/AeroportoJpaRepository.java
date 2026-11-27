package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.rede.Aeroporto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeroportoJpaRepository extends JpaRepository<Aeroporto, String> {

    List<Aeroporto> findAllByOrderByCodigo();
}
