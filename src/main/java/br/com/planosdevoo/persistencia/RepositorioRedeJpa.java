package br.com.planosdevoo.persistencia;

import br.com.planosdevoo.dominio.rede.Aeroporto;
import br.com.planosdevoo.dominio.rede.Aerovia;
import br.com.planosdevoo.dominio.rede.RepositorioRede;
import br.com.planosdevoo.dominio.rede.Vaga;
import br.com.planosdevoo.persistencia.jpa.AeroportoJpaRepository;
import br.com.planosdevoo.persistencia.jpa.AeroviaJpaRepository;
import br.com.planosdevoo.persistencia.jpa.VagaJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Adaptador Spring Data JPA da porta {@link RepositorioRede}. */
@Repository
public class RepositorioRedeJpa implements RepositorioRede {

    private final AeroportoJpaRepository aeroportos;
    private final AeroviaJpaRepository aerovias;
    private final VagaJpaRepository vagas;

    public RepositorioRedeJpa(AeroportoJpaRepository aeroportos, AeroviaJpaRepository aerovias, VagaJpaRepository vagas) {
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
        this.vagas = vagas;
    }

    @Override
    public List<Aeroporto> aeroportos() {
        return aeroportos.findAllByOrderByCodigo();
    }

    @Override
    public Optional<Aeroporto> aeroporto(String codigo) {
        return codigo == null ? Optional.empty() : aeroportos.findById(codigo.trim().toUpperCase());
    }

    @Override
    public boolean existeAeroporto(String codigo) {
        return codigo != null && aeroportos.existsById(codigo.trim().toUpperCase());
    }

    @Override
    public Aeroporto salvar(Aeroporto aeroporto) {
        return aeroportos.save(aeroporto);
    }

    @Override
    public List<Aerovia> aerovias() {
        return aerovias.findAllByOrderById();
    }

    @Override
    public Optional<Aerovia> aerovia(String id) {
        return id == null ? Optional.empty() : aerovias.findById(id.trim().toUpperCase());
    }

    @Override
    public boolean existeAerovia(String id) {
        return id != null && aerovias.existsById(id.trim().toUpperCase());
    }

    @Override
    public Aerovia salvar(Aerovia aerovia) {
        return aerovias.save(aerovia);
    }

    @Override
    public Optional<Vaga> vaga(String codigoAeroporto, int numero) {
        return vagas.findByAeroportoCodigoAndNumero(codigoAeroporto, numero);
    }

    @Override
    public List<Vaga> vagasDe(String codigoAeroporto) {
        return vagas.findByAeroportoCodigoOrderByNumero(codigoAeroporto);
    }
}
