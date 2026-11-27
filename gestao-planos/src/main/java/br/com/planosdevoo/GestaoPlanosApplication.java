package br.com.planosdevoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Backend de gestão de planos de voo. Na etapa 1 também hospeda, como módulo separado
 * ({@code br.com.planosdevoo.rede}), o cadastro da rede aérea que será extraído na etapa 3.
 */
@SpringBootApplication
public class GestaoPlanosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoPlanosApplication.class, args);
    }
}
