package br.com.planosdevoo.gestao.domain.model.frota.regras;

import br.com.planosdevoo.gestao.domain.model.rede.Altitude;
import br.com.planosdevoo.gestao.domain.model.tempo.IntervaloDeTempo;

import java.util.Optional;

/** Regra de operação de uma categoria de aeronave (padrão Strategy). */
public interface RegraOperacao {

    /** @return mensagem descrevendo a violação, ou vazio se a operação é permitida */
    Optional<String> verificar(Altitude altitude, IntervaloDeTempo uso);

    String descricao();
}
