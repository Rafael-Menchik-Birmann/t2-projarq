package br.com.planosdevoo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacaoDaApi(@Value("${app.data-referencia}") String dataReferencia) {
        return new OpenAPI().info(new Info()
                .title("Sistema de Gestão de Planos de Voo")
                .version("1.0.0")
                .description("""
                        API REST para criação, validação e gerenciamento de planos de voo, com controle de \
                        ocupação de altitudes nas aerovias e de vagas nos aeroportos (slots de 1 hora).

                        **Data de referência dos dados iniciais: %s.** Use-a nas consultas de disponibilidade \
                        e nos testes de validação, conflito, aprovação e cancelamento.

                        Horários em hora local (America/Sao_Paulo), formato ISO-8601 sem fuso, \
                        com precisão de minutos (ex.: `%sT10:40:00`).
                        """.formatted(dataReferencia, dataReferencia)));
    }
}
