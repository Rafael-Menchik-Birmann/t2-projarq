package br.com.planosdevoo.gestao.domain.ports.in.usecases.frota;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;

/** UC06 — cadastrar aeronave. */
public interface CadastrarAeronaveUseCase {

    Aeronave cadastrar(CadastrarAeronaveCommand comando);
}
