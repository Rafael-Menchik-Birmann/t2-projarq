package br.com.planosdevoo.dominio.validacao;

/**
 * Regra violada por um plano.
 *
 * @param categoria grupo da regra (percurso, horários, aeronave, autonomia, disponibilidade)
 * @param codigo    identificador estável da regra (útil para clientes da API e para testes)
 * @param trecho    ordem do trecho envolvido, ou {@code null} se a violação é do plano como um todo
 * @param mensagem  descrição legível
 */
public record Violacao(Categoria categoria, String codigo, Integer trecho, String mensagem) {

    public enum Categoria {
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
