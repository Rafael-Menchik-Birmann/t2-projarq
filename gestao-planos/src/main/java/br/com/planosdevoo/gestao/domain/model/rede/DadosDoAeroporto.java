package br.com.planosdevoo.gestao.domain.model.rede;

import java.util.List;
import java.util.Objects;

/** Visão da gestão sobre um aeroporto do cadastro: código, nome e números das vagas cadastradas. */
public record DadosDoAeroporto(String codigo, String nome, List<Integer> vagas) {

    public DadosDoAeroporto {
        Objects.requireNonNull(codigo, "código do aeroporto");
        vagas = List.copyOf(vagas);
    }

    public boolean possuiVaga(int numero) {
        return vagas.contains(numero);
    }

    public VagaRef vaga(int numero) {
        return new VagaRef(codigo, numero);
    }
}
