package br.com.planosdevoo.aplicacao.dto;

import br.com.planosdevoo.dominio.validacao.Violacao;

import java.util.List;

public record ValidacaoDTO(Long planoId, boolean valido, List<Violacao> violacoes, RecursosDTO recursosNecessarios) {
}
