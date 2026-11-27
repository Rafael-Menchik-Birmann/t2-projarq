package br.com.planosdevoo.gestao.domain.model.frota;

import br.com.planosdevoo.gestao.domain.model.comum.RegraDeNegocioException;

import java.util.Objects;

/** Piloto: identificador único e nome. */
public class Piloto {

    private final Long id;
    private final String nome;

    /** Novo piloto (o identificador é atribuído pela persistência). */
    public Piloto(String nome) {
        this(null, nome);
    }

    /** Reconstituição de um piloto já persistido. */
    public Piloto(Long id, String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome do piloto é obrigatório.");
        }
        this.id = id;
        this.nome = nome.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piloto outro)) return false;
        return id != null && id.equals(outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
