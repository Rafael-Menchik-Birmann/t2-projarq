package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

/** UC18 — aprovar plano: revalida e efetiva TODAS as reservas, numa única unidade de trabalho. */
public interface AprovarPlanoUseCase {

    ResultadoAprovacao aprovar(Long planoId, String usuario);
}
