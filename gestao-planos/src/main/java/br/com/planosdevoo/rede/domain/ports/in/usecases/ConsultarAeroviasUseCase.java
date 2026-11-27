package br.com.planosdevoo.rede.domain.ports.in.usecases;

import br.com.planosdevoo.rede.domain.model.Aerovia;

import java.util.List;

/** UC03 — consultar aerovias (todas, ou filtradas por origem e/ou destino) e uma aerovia por identificador. */
public interface ConsultarAeroviasUseCase {

    /** @param origem  filtro opcional ({@code null} = qualquer)
     *  @param destino filtro opcional ({@code null} = qualquer) */
    List<Aerovia> listarAerovias(String origem, String destino);

    Aerovia buscarAerovia(String id);
}
