package br.com.planosdevoo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Relógio da aplicação. "Agora" é usado para decidir se um plano aprovado já foi
 * executado (não pode ser cancelado) e para exigir partida futura na aprovação.
 * <p>
 * Por padrão é o relógio do sistema no fuso configurado. Para testes ou simulações é
 * possível fixar o instante com {@code app.relogio.agora=2027-01-15T12:00:00}.
 */
@Configuration
public class RelogioConfig {

    @Bean
    public Clock relogio(@Value("${app.relogio.zona:America/Sao_Paulo}") String zona,
                         @Value("${app.relogio.agora:}") String agoraFixo) {
        ZoneId zoneId = ZoneId.of(zona);
        if (agoraFixo == null || agoraFixo.isBlank()) {
            return Clock.system(zoneId);
        }
        return Clock.fixed(LocalDateTime.parse(agoraFixo).atZone(zoneId).toInstant(), zoneId);
    }
}
