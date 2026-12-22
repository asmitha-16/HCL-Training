package com.campus.library.books.mapper;

import com.campus.library.books.dto.BookDtos.*;
import com.campus.library.books.model.AuthorEntity;
import com.campus.library.books.model.BookEntity;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookResponse toResponse(BookEntity entity) {
        return new BookResponse(
                entity.getId(),
                entity.getAuthorId(),
                entity.getIsbn(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getCategory(),
                entity.getTotalCopies(),
                entity.getAvailableCopies(),
                entity.getCreatedAt()
        );
    }

    public AuthorResponse toAuthorResponse(AuthorEntity author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getDepartment());
    }
}
