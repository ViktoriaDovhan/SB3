package com.football.ua.config;

import com.football.ua.util.ContentFilter;
import com.football.ua.util.ProfanityContentFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.Set;

@Configuration
public class AppConfig {

    @Bean
    public ContentFilter contentFilter() {
        return new ProfanityContentFilter(Set.of("spam", "xxx", "offensive"));
    }

    @Bean
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
