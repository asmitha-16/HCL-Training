package com.hcl.assignment7.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Provides an injectable UTC clock so JWT expiry validation can be tested deterministically.
 */
@Configuration
public class TimeConfig {

    @Bean
    public Clock systemUtcClock() {
        return Clock.systemUTC();
    }
}
