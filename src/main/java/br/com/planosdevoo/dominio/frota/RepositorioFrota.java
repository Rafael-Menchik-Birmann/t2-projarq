package br.com.planosdevoo.dominio.frota;

import java.util.List;
import java.util.Optional;

/** Porta de persistência de pilotos e aeronaves. */
public interface RepositorioFrota {

    List<Piloto> pilotos();

    Optional<Piloto> piloto(Long id);

    Piloto salvar(Piloto piloto);

    List<Aeronave> aeronaves();

    Optional<Aeronave> aeronave(String prefixo);

    boolean existeAeronave(String prefixo);

    Aeronave salvar(Aeronave aeronave);
}
