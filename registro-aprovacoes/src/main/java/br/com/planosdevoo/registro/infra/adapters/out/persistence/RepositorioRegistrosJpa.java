package br.com.planosdevoo.registro.infra.adapters.out.persistence;

import br.com.planosdevoo.registro.domain.model.RegistroDeAprovacao;
import br.com.planosdevoo.registro.domain.model.RegistroDuplicadoException;
import br.com.planosdevoo.registro.domain.ports.out.repositories.RepositorioRegistros;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RepositorioRegistrosJpa implements RepositorioRegistros {

    private final RegistroSpringDataRepository repositorio;

    public RepositorioRegistrosJpa(RegistroSpringDataRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean existeEvento(UUID eventoId) {
        return repositorio.existsByEventoId(eventoId);
    }

    @Override
    public boolean existePlano(Long planoId) {
        return repositorio.existsByPlanoId(planoId);
    }

    @Override
    public void salvar(RegistroDeAprovacao registro) {
        try {
            repositorio.saveAndFlush(RegistroJpaEntity.de(registro));
        } catch (DataIntegrityViolationException e) {
            throw new RegistroDuplicadoException("Aprovação do plano " + registro.planoId() + " já registrada.");
        }
    }

    @Override
    public Optional<RegistroDeAprovacao> doPlano(Long planoId) {
        return repositorio.findByPlanoId(planoId).map(RegistroJpaEntity::paraDominio);
    }

    @Override
    public List<RegistroDeAprovacao> todos() {
        return repositorio.findAllByOrderByPlanoIdAsc().stream().map(RegistroJpaEntity::paraDominio).toList();
    }
}
