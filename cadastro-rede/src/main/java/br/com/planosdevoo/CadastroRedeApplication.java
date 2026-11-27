package br.com.planosdevoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço de cadastro da rede aérea: aeroportos, vagas cadastradas e aerovias. Dono exclusivo
 * desses dados (banco próprio). Contrato HTTP genérico, sem depender da gestão de planos.
 * O código de {@code br.com.planosdevoo.rede} é o mesmo módulo que rodava no monólito até a etapa 2.
 */
@SpringBootApplication
public class CadastroRedeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CadastroRedeApplication.class, args);
    }
}
