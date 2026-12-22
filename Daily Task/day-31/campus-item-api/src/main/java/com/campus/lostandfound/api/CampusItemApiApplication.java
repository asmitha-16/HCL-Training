package com.campus.lostandfound.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "Campus Lost & Found Portal API (JFS-40)",
                version = "1.0.0",
                description = "Standardized OpenAPI 3.0 contract covering M1 Auth, M2 Lost/Found Intake, M3 Auto-Matching, M4 Claims & Handover, and M5 Analytics.",
                contact = @Contact(name = "Campus Safety Engineering", email = "lostfound@campus.edu")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Campus Portal Server"),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT Bearer authentication token issued by auth-service (NFR-01)"
)
@SpringBootApplication
public class CampusItemApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusItemApiApplication.class, args);
    }
}
