package com.axity.renta.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    /** Reloj inyectable: permite fijar la fecha en las pruebas unitarias. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
