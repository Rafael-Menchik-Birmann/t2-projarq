package br.com.planosdevoo.gestao.domain.ports.in.usecases.frota;

import br.com.planosdevoo.gestao.domain.model.frota.Piloto;

/** UC05 — cadastrar piloto. */
public interface CadastrarPilotoUseCase {

    Piloto cadastrar(CadastrarPilotoCommand comando);
}
