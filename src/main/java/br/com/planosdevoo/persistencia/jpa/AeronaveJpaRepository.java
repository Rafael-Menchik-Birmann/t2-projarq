package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.frota.Aeronave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeronaveJpaRepository extends JpaRepository<Aeronave, String> {

    List<Aeronave> findAllByOrderByPrefixo();
}
