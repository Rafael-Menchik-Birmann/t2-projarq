package br.com.planosdevoo.rede.infra.adapters.out.persistence;

import br.com.planosdevoo.rede.domain.model.Aeroporto;
import br.com.planosdevoo.rede.domain.ports.out.repositories.RepositorioAeroportos;
import br.com.planosdevoo.rede.infra.adapters.out.persistence.entity.AeroportoJpaEntity;
import br.com.planosdevoo.rede.infra.adapters.out.persistence.entity.VagaJpaEntity;
import br.com.planosdevoo.rede.infra.adapters.out.persistence.springdata.AeroportoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Adaptador de saída: aeroportos e vagas no banco do cadastro (mapeando domínio ↔ entidade JPA). */
@Component
public class RepositorioAeroportosJpa implements RepositorioAeroportos {

    private final AeroportoSpringDataRepository repositorio;

    public RepositorioAeroportosJpa(AeroportoSpringDataRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Aeroporto> todos() {
        return repositorio.findAllByOrderByCodigo().stream().map(RepositorioAeroportosJpa::paraDominio).toList();
    }

    @Override
    public Optional<Aeroporto> porCodigo(String codigo) {
        return codigo == null ? Optional.empty() : repositorio.findById(codigo).map(RepositorioAeroportosJpa::paraDominio);
    }

    @Override
    public boolean existe(String codigo) {
        return codigo != null && repositorio.existsById(codigo);
    }

    @Override
    public Aeroporto salvar(Aeroporto aeroporto) {
        AeroportoJpaEntity entidade = new AeroportoJpaEntity(aeroporto.getCodigo(), aeroporto.getNome());
        aeroporto.getVagas().forEach(entidade::adicionarVaga);
        return paraDominio(repositorio.saveAndFlush(entidade));
    }

    static Aeroporto paraDominio(AeroportoJpaEntity e) {
        return new Aeroporto(e.getCodigo(), e.getNome(), e.getVagas().stream().map(VagaJpaEntity::getNumero).toList());
    }
}
