package br.com.planosdevoo.gestao.infra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Relógio da aplicação; {@code app.relogio.agora} fixa o "agora" para testes e simulações. */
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
