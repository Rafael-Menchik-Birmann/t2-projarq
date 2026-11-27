package br.com.planosdevoo.registro.domain.model;

/** Lançada pela persistência quando outro consumidor gravou o mesmo evento/plano concorrentemente. */
public class RegistroDuplicadoException extends RuntimeException {
    public RegistroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
