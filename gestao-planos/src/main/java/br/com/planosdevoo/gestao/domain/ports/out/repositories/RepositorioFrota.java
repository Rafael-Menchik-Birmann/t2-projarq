package br.com.planosdevoo.gestao.domain.ports.out.repositories;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;

import java.util.List;
import java.util.Optional;

/** Porta de saída: persistência de pilotos e aeronaves. */
public interface RepositorioFrota {

    List<Piloto> pilotos();

    Optional<Piloto> piloto(Long id);

    Piloto salvar(Piloto piloto);

    List<Aeronave> aeronaves();

    Optional<Aeronave> aeronave(String prefixo);

    boolean existeAeronave(String prefixo);

    Aeronave salvar(Aeronave aeronave);
}
