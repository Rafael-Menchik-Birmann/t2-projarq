package br.com.planosdevoo.rede.domain.ports.out.repositories;

import br.com.planosdevoo.rede.domain.model.Aeroporto;

import java.util.List;
import java.util.Optional;

public interface RepositorioAeroportos {

    List<Aeroporto> todos();

    Optional<Aeroporto> porCodigo(String codigo);

    boolean existe(String codigo);

    Aeroporto salvar(Aeroporto aeroporto);
}
