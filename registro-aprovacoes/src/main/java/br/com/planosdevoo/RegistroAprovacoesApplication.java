package br.com.planosdevoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço de registro histórico das aprovações. Consome as mensagens "plano aprovado" do RabbitMQ,
 * guarda uma cópia dos dados recebidos no próprio banco e oferece consulta REST. Não chama a gestão nem o
 * cadastro para reconstruir o conteúdo.
 */
@SpringBootApplication
public class RegistroAprovacoesApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegistroAprovacoesApplication.class, args);
    }
}
