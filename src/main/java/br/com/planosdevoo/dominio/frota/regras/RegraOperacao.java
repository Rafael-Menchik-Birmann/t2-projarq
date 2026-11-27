package br.com.planosdevoo.dominio.frota.regras;

import br.com.planosdevoo.dominio.rede.Altitude;
import br.com.planosdevoo.dominio.tempo.IntervaloDeTempo;

import java.util.Optional;

/**
 * Regra de operação de uma categoria de aeronave (padrão Strategy).
 * Novas regras informadas pelo professor são acomodadas criando novas implementações,
 * sem alterar o validador nem as demais regras.
 */
public interface RegraOperacao {

    /**
     * @param altitude altitude utilizada no trecho
     * @param uso      período de utilização da aerovia [entrada, chegada)
     * @return mensagem descrevendo a violação, ou vazio se a operação é permitida
     */
    Optional<String> verificar(Altitude altitude, IntervaloDeTempo uso);

    /** Descrição legível da regra (exibida na consulta de aeronaves). */
    String descricao();
}
