package br.com.planosdevoo.gestao.domain.ports.in.usecases.registro;

import br.com.planosdevoo.gestao.domain.model.eventos.SituacaoDePublicacao;

/** Recoloca a comunicação da aprovação de um plano na fila de envio (o consumidor é idempotente). */
public interface ReenviarAprovacaoUseCase {

    SituacaoDePublicacao reenviar(Long planoId);
}
