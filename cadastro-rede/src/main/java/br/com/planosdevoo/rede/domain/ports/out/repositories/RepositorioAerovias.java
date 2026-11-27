package br.com.planosdevoo.rede.domain.ports.out.repositories;

import br.com.planosdevoo.rede.domain.model.Aerovia;

import java.util.List;
import java.util.Optional;

public interface RepositorioAerovias {

    /** Aerovias com a origem e/ou destino informados ({@code null} = sem filtro). */
    List<Aerovia> filtrar(String origem, String destino);

    Optional<Aerovia> porId(String id);

    boolean existe(String id);

    Aerovia salvar(Aerovia aerovia);
}
