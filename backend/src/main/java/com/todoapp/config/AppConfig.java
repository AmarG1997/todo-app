package com.todoapp.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Sets the time zone for "today" and switches the timer for background work on. */
@Configuration
@EnableScheduling
public class AppConfig {

    @Bean
    public Clock clock(@Value("${app.time-zone}") ZoneId timeZone) {
        return Clock.system(timeZone);
    }
}
