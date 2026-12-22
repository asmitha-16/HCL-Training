package com.campus.library.books;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "School Library Books API",
                version = "1.0.0",
                description = "Code-first OpenAPI 3.0 specification for School Library Book CRUD operations.",
                contact = @Contact(name = "Campus Engineering", email = "library-api@campus.edu")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Development Server")
)
@SpringBootApplication
public class BooksApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(BooksApiApplication.class, args);
    }
}
