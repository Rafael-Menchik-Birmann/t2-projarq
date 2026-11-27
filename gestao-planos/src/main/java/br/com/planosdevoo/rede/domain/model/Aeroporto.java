package br.com.planosdevoo.rede.domain.model;

import br.com.planosdevoo.rede.domain.model.excecoes.RegraDeNegocioException;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Aeroporto identificado por código único, com nome e vagas de estacionamento cadastradas
 * (numeradas de 1 a N). Este serviço é dono da EXISTÊNCIA das vagas; a ocupação delas
 * (reservas por slot) pertence à gestão de planos.
 */
public class Aeroporto {

    private final String codigo;
    private final String nome;
    private final List<Integer> vagas;

    /** Novo aeroporto com vagas numeradas de 1 a {@code quantidadeVagas}. */
    public Aeroporto(String codigo, String nome, int quantidadeVagas) {
        this(codigo, nome, numerar(quantidadeVagas));
    }

    /** Reconstituição a partir da persistência. */
    public Aeroporto(String codigo, String nome, List<Integer> vagas) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("[A-Z0-9]{3,4}")) {
            throw new RegraDeNegocioException("Código de aeroporto inválido: use 3 ou 4 letras/dígitos (ex.: POA).");
        }
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome do aeroporto é obrigatório.");
        }
        if (vagas == null || vagas.isEmpty()) {
            throw new RegraDeNegocioException("O aeroporto deve possuir ao menos uma vaga.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.vagas = List.copyOf(vagas);
    }

    private static List<Integer> numerar(int quantidade) {
        if (quantidade < 1) {
            throw new RegraDeNegocioException("O aeroporto deve possuir ao menos uma vaga.");
        }
        return IntStream.rangeClosed(1, quantidade).boxed().toList();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public List<Integer> getVagas() {
        return vagas;
    }

    public int quantidadeVagas() {
        return vagas.size();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Aeroporto outro && codigo.equals(outro.codigo));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(codigo);
    }
}
