package br.com.planosdevoo.gestao.infra.adapters.in.rest.dto.response;

public record AprovacaoResponse(PlanoResponse plano, int reservasEfetivadas, RecursosResponse recursosReservados) {
}
