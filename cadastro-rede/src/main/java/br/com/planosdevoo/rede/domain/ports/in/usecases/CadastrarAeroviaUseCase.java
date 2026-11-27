package br.com.planosdevoo.rede.domain.ports.in.usecases;

import br.com.planosdevoo.rede.domain.model.Aerovia;

/** UC04 — cadastrar aerovia (os aeroportos de origem e destino precisam existir neste cadastro). */
public interface CadastrarAeroviaUseCase {

    Aerovia cadastrar(CadastrarAeroviaCommand comando);
}
