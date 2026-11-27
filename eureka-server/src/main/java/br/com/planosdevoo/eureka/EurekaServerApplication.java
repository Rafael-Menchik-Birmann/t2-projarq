package br.com.planosdevoo.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de nomes: mantém o catálogo das instâncias registradas (gestão, cadastro, registro, gateway).
 * Não transporta requisições de negócio nem mensagens: o gateway e a gestão apenas CONSULTAM o catálogo
 * para resolver nomes lógicos (lb://gestao-planos) em host:porta.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
