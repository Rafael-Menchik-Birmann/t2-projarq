package br.com.planosdevoo.registro.domain.ports.out.repositories;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Porta de saída: persistência dos registros. Unicidade garantida por eventoId e por planoId. */
public interface RepositorioRegistros {

    boolean existeEvento(UUID eventoId);

    boolean existePlano(Long planoId);

    /** @throws br.com.planosdevoo.registro.domain.model.RegistroDuplicadoException se violar a unicidade */
    void salvar(RegistroDeAprovacao registro);

    Optional<RegistroDeAprovacao> doPlano(Long planoId);

    List<RegistroDeAprovacao> todos();
}
