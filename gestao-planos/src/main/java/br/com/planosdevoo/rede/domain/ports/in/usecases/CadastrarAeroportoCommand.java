package br.com.planosdevoo.rede.domain.ports.in.usecases;

public record CadastrarAeroportoCommand(String codigo, String nome, int quantidadeVagas) {
}
