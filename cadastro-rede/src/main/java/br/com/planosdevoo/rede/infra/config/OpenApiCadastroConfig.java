package br.com.planosdevoo.rede.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiCadastroConfig {

    @Bean
    public OpenAPI documentacaoDoCadastro() {
        return new OpenAPI().info(new Info()
                .title("Cadastro da rede aérea")
                .version("1.0.0")
                .description("""
                        Aeroportos (código único, nome e vagas identificáveis) e aerovias orientadas (identificador único, \
                        origem, destino e distância). Aerovias são imutáveis; identificadores repetidos nunca substituem \
                        registros existentes (409). Erros em RFC 7807: 400, 404, 409, 422.

                        Este serviço só registra a EXISTÊNCIA das vagas; a ocupação delas pertence a quem as reserva.
                        """));
    }
}
