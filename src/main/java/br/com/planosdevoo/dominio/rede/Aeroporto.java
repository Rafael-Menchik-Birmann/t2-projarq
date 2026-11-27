package br.com.planosdevoo.dominio.rede;

import br.com.planosdevoo.dominio.comum.RegraDeNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Aeroporto identificado por código único. É dono (composição) das suas vagas
 * de estacionamento, numeradas de 1 a N. Qualquer vaga aceita qualquer aeronave.
 */
@Entity
@Table(name = "aeroporto")
public class Aeroporto {

    @Id
    @Column(name = "codigo", length = 10)
    private String codigo;

    @Column(name = "nome", nullable = false)
    private String nome;

    @OneToMany(mappedBy = "aeroporto", cascade = CascadeType.ALL)
    @OrderBy("numero")
    private List<Vaga> vagas = new ArrayList<>();

    protected Aeroporto() {
        // JPA
    }

    public Aeroporto(String codigo, String nome, int quantidadeVagas) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("[A-Z0-9]{3,4}")) {
            throw new RegraDeNegocioException("Código de aeroporto inválido: use 3 ou 4 letras/dígitos (ex.: POA).");
        }
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome do aeroporto é obrigatório.");
        }
        if (quantidadeVagas < 1) {
            throw new RegraDeNegocioException("O aeroporto deve possuir ao menos uma vaga.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        for (int numero = 1; numero <= quantidadeVagas; numero++) {
            vagas.add(new Vaga(this, numero));
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public List<Vaga> getVagas() {
        return Collections.unmodifiableList(vagas);
    }

    public int quantidadeVagas() {
        return vagas.size();
    }

    public Optional<Vaga> vaga(int numero) {
        return vagas.stream().filter(v -> v.getNumero() == numero).findFirst();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aeroporto outro)) return false;
        return codigo != null && codigo.equals(outro.getCodigo());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(codigo);
    }

    @Override
    public String toString() {
        return codigo;
    }
}
