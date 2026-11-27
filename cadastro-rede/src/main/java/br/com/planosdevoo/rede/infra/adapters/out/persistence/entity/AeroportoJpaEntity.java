package br.com.planosdevoo.rede.infra.adapters.out.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "aeroporto")
public class AeroportoJpaEntity {

    @Id
    @Column(name = "codigo", length = 10)
    private String codigo;

    @Column(name = "nome", nullable = false)
    private String nome;

    @OneToMany(mappedBy = "aeroporto", cascade = CascadeType.ALL)
    @OrderBy("numero")
    private List<VagaJpaEntity> vagas = new ArrayList<>();

    protected AeroportoJpaEntity() {
    }

    public AeroportoJpaEntity(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public void adicionarVaga(int numero) {
        vagas.add(new VagaJpaEntity(this, numero));
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public List<VagaJpaEntity> getVagas() {
        return vagas;
    }
}
