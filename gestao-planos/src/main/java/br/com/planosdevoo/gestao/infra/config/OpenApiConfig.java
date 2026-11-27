package br.com.planosdevoo.gestao.infra.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacaoDaApi(@Value("${app.data-referencia}") String dataReferencia) {
        return new OpenAPI()
                .info(new Info()
                        .title("Gestão de Planos de Voo")
                        .version("2.0.0")
                        .description("""
                                Gestão de planos de voo, frota e ocupação (altitudes e vagas em slots de 1 hora).

                                **Autenticação:** HTTP Basic (usuários iniciais: ana/ana123, bruno/bruno123, carla/carla123). \
                                Somente o criador de um plano pode alterá-lo, validá-lo, aprová-lo, abandoná-lo ou cancelá-lo.

                                **Data de referência dos dados iniciais: %s.**
                                """.formatted(dataReferencia)))
                .components(new Components().addSecuritySchemes("basic",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basic"));
    }
}
