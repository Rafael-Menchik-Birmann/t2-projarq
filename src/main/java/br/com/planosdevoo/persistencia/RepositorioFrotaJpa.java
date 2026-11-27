package br.com.planosdevoo.persistencia;

import br.com.planosdevoo.dominio.frota.Aeronave;
import br.com.planosdevoo.dominio.frota.Piloto;
import br.com.planosdevoo.dominio.frota.RepositorioFrota;
import br.com.planosdevoo.persistencia.jpa.AeronaveJpaRepository;
import br.com.planosdevoo.persistencia.jpa.PilotoJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador Spring Data JPA da porta {@link RepositorioFrota}. */
@Repository
public class RepositorioFrotaJpa implements RepositorioFrota {

    private final PilotoJpaRepository pilotos;
    private final AeronaveJpaRepository aeronaves;

    public RepositorioFrotaJpa(PilotoJpaRepository pilotos, AeronaveJpaRepository aeronaves) {
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
    }

    @Override
    public List<Piloto> pilotos() {
        return pilotos.findAllByOrderById();
    }

    @Override
    public Optional<Piloto> piloto(Long id) {
        return id == null ? Optional.empty() : pilotos.findById(id);
    }

    @Override
    public Piloto salvar(Piloto piloto) {
        return pilotos.save(piloto);
    }

    @Override
    public List<Aeronave> aeronaves() {
        return aeronaves.findAllByOrderByPrefixo();
    }

    @Override
    public Optional<Aeronave> aeronave(String prefixo) {
        return prefixo == null ? Optional.empty() : aeronaves.findById(prefixo.trim().toUpperCase());
    }

    @Override
    public boolean existeAeronave(String prefixo) {
        return prefixo != null && aeronaves.existsById(prefixo.trim().toUpperCase());
    }

    @Override
    public Aeronave salvar(Aeronave aeronave) {
        return aeronaves.save(aeronave);
    }
}
