package br.com.planosdevoo.rede.infra.adapters.out.persistence;

import br.com.planosdevoo.rede.domain.model.Aerovia;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAerovias;
import br.com.planosdevoo.rede.infra.adapters.out.persistence.entity.AeroviaJpaEntity;
import br.com.planosdevoo.rede.infra.adapters.out.persistence.springdata.AeroviaSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RepositorioAeroviasJpa implements RepositorioAerovias {

    private final AeroviaSpringDataRepository repositorio;

    public RepositorioAeroviasJpa(AeroviaSpringDataRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Aerovia> filtrar(String origem, String destino) {
        List<AeroviaJpaEntity> encontradas;
        if (origem != null && destino != null) {
            encontradas = repositorio.findByOrigemAndDestinoOrderById(origem, destino);
        } else if (origem != null) {
            encontradas = repositorio.findByOrigemOrderById(origem);
        } else if (destino != null) {
            encontradas = repositorio.findByDestinoOrderById(destino);
        } else {
            encontradas = repositorio.findAllByOrderById();
        }
        return encontradas.stream().map(RepositorioAeroviasJpa::paraDominio).toList();
    }

    @Override
    public Optional<Aerovia> porId(String id) {
        return id == null ? Optional.empty() : repositorio.findById(id).map(RepositorioAeroviasJpa::paraDominio);
    }

    @Override
    public boolean existe(String id) {
        return id != null && repositorio.existsById(id);
    }

    @Override
    public Aerovia salvar(Aerovia aerovia) {
        return paraDominio(repositorio.saveAndFlush(
                new AeroviaJpaEntity(aerovia.getId(), aerovia.getOrigem(), aerovia.getDestino(), aerovia.getDistanciaKm())));
    }

    static Aerovia paraDominio(AeroviaJpaEntity e) {
        return new Aerovia(e.getId(), e.getOrigem(), e.getDestino(), e.getDistanciaKm());
    }
}
