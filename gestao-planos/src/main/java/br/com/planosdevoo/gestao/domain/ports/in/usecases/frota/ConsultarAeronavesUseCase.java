package br.com.planosdevoo.gestao.domain.ports.in.usecases.frota;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;

import java.util.List;

/** UC06 — consultar aeronaves. */
public interface ConsultarAeronavesUseCase {

    List<Aeronave> listarAeronaves();

    Aeronave buscarAeronave(String prefixo);
}
