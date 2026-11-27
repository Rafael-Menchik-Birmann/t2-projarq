package br.com.planosdevoo.gestao.domain.model.comum;

/**
 * Outro plano reservou o mesmo recurso no mesmo slot enquanto esta aprovação gravava as reservas
 * (detectado pela restrição de unicidade da persistência). Nenhuma reserva da tentativa permanece.
 */
public class ConflitoDeReservaException extends RuntimeException {
    public ConflitoDeReservaException(String mensagem) {
        super(mensagem);
    }
}
