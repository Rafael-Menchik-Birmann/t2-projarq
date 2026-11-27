package br.com.planosdevoo.gestao.infra.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Linha da tabela {@code aeronave} (tabela única para todas as categorias; {@code categoria} discrimina).
 * O mapeamento para a subclasse de domínio correta fica no {@code FrotaMapper}.
 */
@Entity
@Table(name = "aeronave")
public class AeronaveJpaEntity {

    @Id
    @Column(name = "prefixo", length = 10)
    private String prefixo;

    @Column(name = "categoria", nullable = false, length = 30)
    private String categoria;

    @Column(name = "velocidade_cruzeiro_kmh", nullable = false)
    private double velocidadeCruzeiroKmh;

    @Column(name = "autonomia_km", nullable = false)
    private double autonomiaKm;

    @Column(name = "empresa_manutencao")
    private String empresaManutencao;

    @Column(name = "companhia_aerea")
    private String companhiaAerea;

    @Column(name = "capacidade_passageiros")
    private Integer capacidadePassageiros;

    @Column(name = "capacidade_carga_toneladas")
    private Double capacidadeCargaToneladas;

    protected AeronaveJpaEntity() {
    }

    public AeronaveJpaEntity(String prefixo, String categoria, double velocidadeCruzeiroKmh, double autonomiaKm,
                             String empresaManutencao, String companhiaAerea, Integer capacidadePassageiros,
                             Double capacidadeCargaToneladas) {
        this.prefixo = prefixo;
        this.categoria = categoria;
        this.velocidadeCruzeiroKmh = velocidadeCruzeiroKmh;
        this.autonomiaKm = autonomiaKm;
        this.empresaManutencao = empresaManutencao;
        this.companhiaAerea = companhiaAerea;
        this.capacidadePassageiros = capacidadePassageiros;
        this.capacidadeCargaToneladas = capacidadeCargaToneladas;
    }

    public String getPrefixo() {
        return prefixo;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getVelocidadeCruzeiroKmh() {
        return velocidadeCruzeiroKmh;
    }

    public double getAutonomiaKm() {
        return autonomiaKm;
    }

    public String getEmpresaManutencao() {
        return empresaManutencao;
    }

    public String getCompanhiaAerea() {
        return companhiaAerea;
    }

    public Integer getCapacidadePassageiros() {
        return capacidadePassageiros;
    }

    public Double getCapacidadeCargaToneladas() {
        return capacidadeCargaToneladas;
    }
}
