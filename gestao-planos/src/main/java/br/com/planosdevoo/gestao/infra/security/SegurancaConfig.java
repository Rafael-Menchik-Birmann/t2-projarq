package br.com.planosdevoo.gestao.infra.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

/**
 * Autenticação HTTP Basic, sem sessão. Regras:
 * <ul>
 *   <li>documentação (Swagger/OpenAPI) e health: públicos;</li>
 *   <li>cadastro da rede (/api/aeroportos, /api/aerovias): público — é dado de referência, usado também
 *       por outros clientes (o mesmo vale quando ele vira microsserviço);</li>
 *   <li>todo o resto (planos, frota, ocupação): exige usuário autenticado. A AUTORIZAÇÃO sobre cada plano
 *       (somente o criador opera sobre ele) é regra de domínio: {@code PlanoDeVoo.exigirCriador}.</li>
 * </ul>
 */
@Configuration
public class SegurancaConfig {

    private static final String NAO_AUTENTICADO = "{\"type\":\"about:blank\",\"title\":\"Não autenticado\",\"status\":401,"
            + "\"detail\":\"Informe usuário e senha válidos (HTTP Basic).\"}";

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/health/**",
                                "/actuator/health", "/actuator/info", "/error").permitAll()
                        .requestMatchers("/api/aeroportos/**", "/api/aerovias/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(SegurancaConfig::naoAutenticado))
                .exceptionHandling(e -> e.authenticationEntryPoint(SegurancaConfig::naoAutenticado));
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeSenhas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private static void naoAutenticado(HttpServletRequest requisicao, HttpServletResponse resposta,
                                       AuthenticationException erro) throws IOException {
        resposta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resposta.setHeader("WWW-Authenticate", "Basic realm=\"planos-de-voo\"");
        resposta.setContentType("application/problem+json;charset=UTF-8");
        resposta.getWriter().write(NAO_AUTENTICADO);
    }
}
