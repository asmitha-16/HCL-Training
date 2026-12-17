package com.hcl.mock6.security;

import com.hcl.mock6.security.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for the Module 6 Spring Security and JWT lab application.
 */
@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecurityLabApplication.class, args);
    }
}
