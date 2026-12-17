package com.hcl.assignment6.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures OpenAPI 3 specification metadata for Swagger UI and /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Record Management REST API")
                        .version("1.0.0")
                        .description("Assignment 6 Spring Boot REST service for managing student records with Bean Validation, @ControllerAdvice centralized error handling, and layered architecture.")
                        .contact(new Contact()
                                .name("Asmitha B (asmitha-16)")
                                .url("https://github.com/asmitha-16/HCL-Training")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                ));
    }
}
