package com.campus.library.books.dto;

import java.time.Instant;

public final class BookDtos {
    private BookDtos() {}

    public record CreateBookRequest(
            String isbn,
            String title,
            String authorId,
            String author,
            String category,
            Integer totalCopies
    ) {}

    public record UpdateBookRequest(
            String isbn,
            String title,
            String author,
            String category,
            Integer totalCopies,
            Integer availableCopies
    ) {}

    public record PatchBookRequest(
            String title,
            String category,
            Integer totalCopies,
            Integer availableCopies
    ) {}

    public record BookResponse(
            String id,
            String authorId,
            String isbn,
            String title,
            String author,
            String category,
            int totalCopies,
            int availableCopies,
            Instant createdAt
    ) {}

    public record AuthorResponse(
            String id,
            String name,
            String department
    ) {}
}
