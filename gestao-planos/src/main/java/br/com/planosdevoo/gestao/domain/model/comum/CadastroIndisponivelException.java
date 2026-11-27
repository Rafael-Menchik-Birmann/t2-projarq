package br.com.planosdevoo.gestao.domain.model.comum;

/**
 * Os dados da rede aérea (aeroportos, vagas, aerovias) não puderam ser obtidos do cadastro:
 * falha de comunicação, tempo de espera esgotado ou serviço indisponível. Diferente de
 * "não encontrado": aqui não se sabe se o recurso existe, por isso nenhuma decisão é tomada.
 */
public class CadastroIndisponivelException extends RuntimeException {
    public CadastroIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public CadastroIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
