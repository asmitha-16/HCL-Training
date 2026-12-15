package com.campus.notificationlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Root Spring IoC configuration combining @ComponentScan with explicit @Bean wiring.
 */
@Configuration
@ComponentScan(basePackages = "com.campus.notificationlab")
public class AppConfig {

    @Bean
    public AlertAuditRecorder alertAuditRecorder() {
        return new AlertAuditRecorder();
    }
}
