package com.hcl.assignment7.security;

import com.hcl.assignment7.security.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Entry point for Assignment 7 — Spring Security and JWT.
 */
@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityJwtApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecurityJwtApplication.class, args);
    }
}
