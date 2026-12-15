package com.campus.library.books.mapper;

import com.campus.library.books.dto.BookDtos.*;
import com.campus.library.books.model.BookEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BookMapper {

    public BookEntity toEntity(String id, CreateBookRequest req) {
        int copies = req.totalCopies() != null ? req.totalCopies() : 1;
        return new BookEntity(
                id,
                req.isbn().trim(),
                req.title().trim(),
                req.author().trim(),
                req.category() != null ? req.category().trim() : "GENERAL",
                copies,
                copies,
                "INTERNAL-SHELF-" + id,
                Instant.now()
        );
    }

    public BookResponse toResponse(BookEntity e) {
        return new BookResponse(
                e.getId(),
                e.getIsbn(),
                e.getTitle(),
                e.getAuthor(),
                e.getCategory(),
                e.getTotalCopies(),
                e.getAvailableCopies(),
                e.getCreatedAt()
        );
    }
}
