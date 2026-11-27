package br.com.planosdevoo.gestao.domain.ports.in.usecases.frota;

import br.com.planosdevoo.gestao.domain.model.frota.Piloto;

import java.util.List;

/** UC05 — consultar pilotos. */
public interface ConsultarPilotosUseCase {

    List<Piloto> listarPilotos();

    Piloto buscarPiloto(Long id);
}
