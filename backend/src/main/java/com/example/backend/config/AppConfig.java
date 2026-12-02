package com.example.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableScheduling
public class AppConfig {

    @Bean
    public Clock applicationClock(@Value("${app.timezone:Indian/Antananarivo}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }
}
