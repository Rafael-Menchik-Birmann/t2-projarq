package br.com.planosdevoo.dominio.frota;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import br.com.planosdevoo.dominio.frota.regras.RegraAltitudesPermitidas;
import br.com.planosdevoo.dominio.frota.regras.RegraOperacao;
import br.com.planosdevoo.dominio.rede.Altitude;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.List;

/** Aeronave particular: opera somente a 25.000, 26.000 e 27.000 pés. */
@Entity
@DiscriminatorValue(AeronaveParticular.CATEGORIA)
public class AeronaveParticular extends Aeronave {

    public static final String CATEGORIA = "PARTICULAR";

    private static final List<RegraOperacao> REGRAS = List.of(
            new RegraAltitudesPermitidas(List.of(Altitude.de(25_000), Altitude.de(26_000), Altitude.de(27_000))));

    @Column(name = "empresa_manutencao")
    private String empresaManutencao;

    protected AeronaveParticular() {
        // JPA
    }

    public AeronaveParticular(String prefixo, double velocidadeCruzeiroKmh, double autonomiaKm, String empresaManutencao) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaKm);
        if (empresaManutencao == null || empresaManutencao.isBlank()) {
            throw new RegraDeNegocioException("A empresa responsável pela manutenção é obrigatória.");
        }
        this.empresaManutencao = empresaManutencao.trim();
    }

    @Override
    public String categoria() {
        return CATEGORIA;
    }

    @Override
    public List<RegraOperacao> regrasDeOperacao() {
        return REGRAS;
    }

    public String getEmpresaManutencao() {
        return empresaManutencao;
    }
}
