package br.com.planosdevoo.rede.domain.ports.in.usecases;

public record CadastrarAeroviaCommand(String id, String origem, String destino, double distanciaKm) {
}
