package br.com.planosdevoo.gestao.domain.ports.in.usecases.registro;

/**
 * Garante que TODO plano que foi aprovado (APROVADO ou, depois, CANCELADO) tenha sua comunicação de
 * aprovação registrada — inclusive os planos da carga inicial. Idempotente: o identificador do evento é
 * estável por plano, então executar de novo (a cada inicialização) não cria duplicatas.
 *
 * @return quantidade de planos aprovados considerados
 */
public interface PublicarAprovacoesExistentesUseCase {

    int publicarAprovacoesExistentes();
}
