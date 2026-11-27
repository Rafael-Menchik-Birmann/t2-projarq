package br.com.planosdevoo.rede.domain.model.excecoes;

/** Violação de uma regra do cadastro da rede (ex.: código inválido, aerovia com origem = destino). */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
