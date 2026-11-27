package br.com.planosdevoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Backend de gestão de planos de voo, frota, ocupação e reservas. O cadastro da rede aérea é obtido do
 * microsserviço {@code cadastro-rede} por HTTP (porta {@code CadastroDaRede}).
 */
@SpringBootApplication
public class GestaoPlanosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoPlanosApplication.class, args);
    }
}
