package br.com.planosdevoo.rede.infra.adapters.in.rest.dto;

import br.com.planosdevoo.rede.domain.model.Aeroporto;

public record AeroportoResponse(String codigo, String nome, int quantidadeVagas) {

    public static AeroportoResponse de(Aeroporto a) {
        return new AeroportoResponse(a.getCodigo(), a.getNome(), a.quantidadeVagas());
    }
}
