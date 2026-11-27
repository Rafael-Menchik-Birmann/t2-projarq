package br.com.planosdevoo.registro.domain.model;

/** A mensagem recebida não respeita o contrato (versão desconhecida, campo obrigatório ausente, JSON inválido). */
public class ConteudoInvalidoException extends RuntimeException {
    public ConteudoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
