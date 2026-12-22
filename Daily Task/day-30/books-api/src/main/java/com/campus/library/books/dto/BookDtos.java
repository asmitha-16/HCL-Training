package com.campus.library.books.dto;

import com.campus.library.books.validation.ValidIsbn;
import jakarta.validation.constraints.*;

import java.time.Instant;

public final class BookDtos {
    private BookDtos() {}

    public record CreateBookRequest(
            @ValidIsbn String isbn,
            @NotBlank(message = "title is required") @Size(min = 2, max = 140) String title,
            @NotBlank(message = "author is required") @Size(min = 2, max = 100) String author,
            @NotBlank(message = "category is required") String category,
            @NotNull(message = "totalCopies is required") @Positive(message = "totalCopies must be >= 1") Integer totalCopies,
            @Email(message = "publisherContactEmail must be valid") String publisherContactEmail
    ) {}

    public record UpdateBookRequest(
            @ValidIsbn String isbn,
            @NotBlank @Size(min = 2, max = 140) String title,
            @NotBlank @Size(min = 2, max = 100) String author,
            @NotBlank String category,
            @NotNull @Positive Integer totalCopies,
            @NotNull @PositiveOrZero Integer availableCopies
    ) {}

    public record BookResponse(
            String id,
            String isbn,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies,
            Instant createdAt
    ) {}
}
