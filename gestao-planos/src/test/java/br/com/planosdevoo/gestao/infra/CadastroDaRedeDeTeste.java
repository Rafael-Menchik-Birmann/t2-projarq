package br.com.planosdevoo.gestao.infra;

import br.com.planosdevoo.gestao.Cenario;
import br.com.planosdevoo.gestao.domain.ports.out.repositories.CadastroDaRede;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Nos testes de integração da gestão, o cadastro da rede (outro serviço) é substituído por um stub em
 * memória com a malha inicial — a mesma porta, outro adaptador. Pode ser "desligado" para simular indisponibilidade.
 */
@TestConfiguration
public class CadastroDaRedeDeTeste {

    public static final Cenario.CadastroEmMemoria CADASTRO = new Cenario.CadastroEmMemoria();

    @Bean
    @Primary
    public CadastroDaRede cadastroDaRedeEmMemoria() {
        return CADASTRO;
    }
}
