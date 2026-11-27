package br.com.planosdevoo.rede.domain.ports.in.usecases;

import br.com.planosdevoo.rede.domain.model.Aeroporto;

import java.util.List;

/** UC01 — consultar aeroportos e suas vagas cadastradas. */
public interface ConsultarAeroportosUseCase {

    List<Aeroporto> listarAeroportos();

    Aeroporto buscarAeroporto(String codigo);

    List<Integer> vagasDoAeroporto(String codigo);
}
