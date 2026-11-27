package br.com.planosdevoo.rede.domain.ports.in.usecases;

import br.com.planosdevoo.rede.domain.model.Aeroporto;

/** UC02 — cadastrar aeroporto. */
public interface CadastrarAeroportoUseCase {

    Aeroporto cadastrar(CadastrarAeroportoCommand comando);
}
