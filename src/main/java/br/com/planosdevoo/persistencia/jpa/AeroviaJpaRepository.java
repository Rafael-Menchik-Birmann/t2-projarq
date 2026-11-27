package br.com.planosdevoo.persistencia.jpa;

import br.com.planosdevoo.dominio.rede.Aerovia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AeroviaJpaRepository extends JpaRepository<Aerovia, String> {

    List<Aerovia> findAllByOrderById();
}
