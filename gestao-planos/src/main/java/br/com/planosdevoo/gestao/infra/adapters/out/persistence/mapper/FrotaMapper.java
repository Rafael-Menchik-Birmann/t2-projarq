package br.com.planosdevoo.gestao.infra.adapters.out.persistence.mapper;

import br.com.planosdevoo.gestao.domain.model.frota.Aeronave;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveCarga;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveComercial;
import br.com.planosdevoo.gestao.domain.model.frota.AeronaveParticular;
import br.com.planosdevoo.gestao.domain.model.frota.AeronavePassageiros;
import br.com.planosdevoo.gestao.domain.model.frota.Piloto;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.AeronaveJpaEntity;
import br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity.PilotoJpaEntity;

/** Domínio ↔ entidades JPA de frota. Uma nova categoria de aeronave exige um novo caso aqui. */
public final class FrotaMapper {

    private FrotaMapper() {
    }

    public static Piloto paraDominio(PilotoJpaEntity e) {
        return new Piloto(e.getId(), e.getNome());
    }

    public static Aeronave paraDominio(AeronaveJpaEntity e) {
        return switch (e.getCategoria()) {
            case AeronaveParticular.CATEGORIA -> new AeronaveParticular(e.getPrefixo(), e.getVelocidadeCruzeiroKmh(),
                    e.getAutonomiaKm(), e.getEmpresaManutencao());
            case AeronavePassageiros.CATEGORIA -> new AeronavePassageiros(e.getPrefixo(), e.getVelocidadeCruzeiroKmh(),
                    e.getAutonomiaKm(), e.getCompanhiaAerea(), e.getCapacidadePassageiros());
            case AeronaveCarga.CATEGORIA -> new AeronaveCarga(e.getPrefixo(), e.getVelocidadeCruzeiroKmh(),
                    e.getAutonomiaKm(), e.getCompanhiaAerea(), e.getCapacidadeCargaToneladas());
            default -> throw new IllegalStateException("Categoria de aeronave desconhecida no banco: " + e.getCategoria());
        };
    }

    public static AeronaveJpaEntity paraEntidade(Aeronave a) {
        String empresa = a instanceof AeronaveParticular p ? p.getEmpresaManutencao() : null;
        String companhia = a instanceof AeronaveComercial c ? c.getCompanhiaAerea() : null;
        Integer passageiros = a instanceof AeronavePassageiros p ? p.getCapacidadePassageiros() : null;
        Double carga = a instanceof AeronaveCarga c ? c.getCapacidadeCargaToneladas() : null;
        return new AeronaveJpaEntity(a.getPrefixo(), a.categoria(), a.getVelocidadeCruzeiroKmh(), a.getAutonomiaKm(),
                empresa, companhia, passageiros, carga);
    }
}
