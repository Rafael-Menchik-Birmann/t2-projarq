package br.com.planosdevoo.rede.infra.adapters.in.rest.dto;

/** Vaga cadastrada: número dentro do aeroporto e identificador legível (ex.: POA-07). */
public record VagaResponse(String aeroporto, int numero, String identificador) {

    public static VagaResponse de(String aeroporto, int numero) {
        return new VagaResponse(aeroporto, numero, aeroporto + "-" + String.format("%02d", numero));
    }
}
