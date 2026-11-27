package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

/** UC19 — cancelar plano aprovado cuja partida ainda não ocorreu, liberando as reservas. */
public interface CancelarPlanoUseCase {

    ResultadoCancelamento cancelar(Long planoId, String usuario);
}
