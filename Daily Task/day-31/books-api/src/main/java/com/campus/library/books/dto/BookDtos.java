package com.campus.library.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public final class BookDtos {
    private BookDtos() {}

    @Schema(description = "Request payload to register a new library book")
    public record CreateBookRequest(
            @Schema(description = "10 or 13 digit ISBN", example = "978-0134685991")
            @NotBlank String isbn,
            @Schema(description = "Book title", example = "Effective Java")
            @NotBlank String title,
            @Schema(description = "Primary author name", example = "Joshua Bloch")
            @NotBlank String author,
            @Schema(description = "Shelf category", example = "JAVA")
            @NotBlank String category,
            @Schema(description = "Total inventory copies", example = "5", minimum = "1")
            @Positive int totalCopies
    ) {}

    @Schema(description = "Book catalog response representation")
    public record BookResponse(
            @Schema(description = "Unique book identifier", example = "BK-101")
            String id,
            @Schema(example = "978-0134685991")
            String isbn,
            @Schema(example = "Effective Java")
            String title,
            @Schema(example = "Joshua Bloch")
            String author,
            @Schema(example = "JAVA")
            String category,
            @Schema(example = "5")
            int totalCopies,
            @Schema(example = "4")
            int availableCopies,
            Instant createdAt
    ) {}
}
