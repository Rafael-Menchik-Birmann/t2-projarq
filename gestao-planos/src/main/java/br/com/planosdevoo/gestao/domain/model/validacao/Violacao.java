package br.com.planosdevoo.gestao.domain.model.validacao;

/**
 * Regra violada por um plano.
 *
 * @param categoria grupo da regra
 * @param codigo    identificador estável da regra
 * @param trecho    ordem do trecho envolvido, ou {@code null} se a violação é do plano como um todo
 * @param mensagem  descrição legível
 */
public record Violacao(Categoria categoria, String codigo, Integer trecho, String mensagem) {

    public enum Categoria {
        REDE,
        PERCURSO,
        HORARIOS,
        AERONAVE,
        AUTONOMIA,
        DISPONIBILIDADE
    }

    public static Violacao doPlano(Categoria categoria, String codigo, String mensagem) {
        return new Violacao(categoria, codigo, null, mensagem);
    }

    public static Violacao doTrecho(Categoria categoria, String codigo, int trecho, String mensagem) {
        return new Violacao(categoria, codigo, trecho, mensagem);
    }
}
