package br.com.planosdevoo.gestao.domain.ports.in.usecases.ocupacao;

import br.com.planosdevoo.gestao.domain.model.validacao.ResultadoValidacao;

/** UC17 — validar plano (não altera a situação e não reserva recursos). */
public interface ValidarPlanoUseCase {

    ResultadoValidacao validar(Long planoId, String usuario);
}
