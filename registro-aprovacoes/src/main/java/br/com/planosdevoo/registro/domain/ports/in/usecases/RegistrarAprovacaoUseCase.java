package br.com.planosdevoo.registro.domain.ports.in.usecases;

/** Registra uma aprovação recebida. IDEMPOTENTE: a mesma aprovação recebida N vezes gera um único registro. */
public interface RegistrarAprovacaoUseCase {

    ResultadoRegistro registrar(RegistrarAprovacaoCommand comando);
}
