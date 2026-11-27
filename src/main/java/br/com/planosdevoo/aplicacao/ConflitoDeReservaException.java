package br.com.planosdevoo.aplicacao;

/**
 * Outro plano reservou concorrentemente um recurso necessário entre a verificação e a
 * gravação das reservas (detectado pela restrição de unicidade do banco). HTTP 409.
 */
public class ConflitoDeReservaException extends RuntimeException {
    public ConflitoDeReservaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
