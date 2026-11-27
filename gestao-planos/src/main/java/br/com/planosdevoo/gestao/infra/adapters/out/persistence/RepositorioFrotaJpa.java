package br.com.planosdevoo.gestao.infra.adapters.out.persistence;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.RepositorioFrota;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PilotoJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper.FrotaMapper;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.AeronaveSpringDataRepository;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.springdata.PilotoSpringDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Adaptador de saída: pilotos e aeronaves no banco da gestão. */
@Component
public class RepositorioFrotaJpa implements RepositorioFrota {

    private final PilotoSpringDataRepository pilotos;
    private final AeronaveSpringDataRepository aeronaves;

    public RepositorioFrotaJpa(PilotoSpringDataRepository pilotos, AeronaveSpringDataRepository aeronaves) {
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
    }

    @Override
    public List<Piloto> pilotos() {
        return pilotos.findAllByOrderById().stream().map(FrotaMapper::paraDominio).toList();
    }

    @Override
    public Optional<Piloto> piloto(Long id) {
        return id == null ? Optional.empty() : pilotos.findById(id).map(FrotaMapper::paraDominio);
    }

    @Override
    public Piloto salvar(Piloto piloto) {
        return FrotaMapper.paraDominio(pilotos.saveAndFlush(new PilotoJpaEntity(piloto.getNome())));
    }

    @Override
    public List<Aeronave> aeronaves() {
        return aeronaves.findAllByOrderByPrefixo().stream().map(FrotaMapper::paraDominio).toList();
    }

    @Override
    public Optional<Aeronave> aeronave(String prefixo) {
        return prefixo == null ? Optional.empty()
                : aeronaves.findById(prefixo.trim().toUpperCase()).map(FrotaMapper::paraDominio);
    }

    @Override
    public boolean existeAeronave(String prefixo) {
        return prefixo != null && aeronaves.existsById(prefixo.trim().toUpperCase());
    }

    @Override
    public Aeronave salvar(Aeronave aeronave) {
        return FrotaMapper.paraDominio(aeronaves.saveAndFlush(FrotaMapper.paraEntidade(aeronave)));
    }
}
