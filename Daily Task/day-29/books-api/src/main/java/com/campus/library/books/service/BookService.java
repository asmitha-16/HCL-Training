package com.campus.library.books.service;

import com.campus.library.books.dto.BookDtos.*;
import com.campus.library.books.mapper.BookMapper;
import com.campus.library.books.model.AuthorEntity;
import com.campus.library.books.model.BookEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BookService {

    private final Map<String, AuthorEntity> authors = new ConcurrentHashMap<>();
    private final Map<String, BookEntity> books = new ConcurrentHashMap<>();
    private final AtomicInteger bookSeq = new AtomicInteger(103);
    private final BookMapper mapper;

    public BookService(BookMapper mapper) {
        this.mapper = mapper;
        seed();
    }

    private void seed() {
        AuthorEntity a1 = new AuthorEntity("AUTH-1", "Joshua Bloch", "Computer Science");
        AuthorEntity a2 = new AuthorEntity("AUTH-2", "Craig Walls", "Software Engineering");
        authors.put(a1.getId(), a1);
        authors.put(a2.getId(), a2);

        BookEntity b1 = new BookEntity("BK-101", "AUTH-1", "978-0134685991", "Effective Java",
                "Joshua Bloch", "JAVA", 5, 4, Instant.now());
        BookEntity b2 = new BookEntity("BK-102", "AUTH-2", "978-1617297571", "Spring in Action",
                "Craig Walls", "SPRING", 3, 2, Instant.now());
        BookEntity b3 = new BookEntity("BK-103", "AUTH-1", "978-0321336781", "Java Puzzlers",
                "Joshua Bloch", "JAVA", 2, 2, Instant.now());
        books.put(b1.getId(), b1);
        books.put(b2.getId(), b2);
        books.put(b3.getId(), b3);
    }

    public List<AuthorResponse> listAuthors() {
        return authors.values().stream()
                .sorted(Comparator.comparing(AuthorEntity::getId))
                .map(mapper::toAuthorResponse)
                .toList();
    }

    public AuthorResponse getAuthorById(String authorId) {
        AuthorEntity author = authors.get(authorId);
        if (author == null) {
            throw new NoSuchElementException("Author not found: " + authorId);
        }
        return mapper.toAuthorResponse(author);
    }

    public List<BookResponse> listBooksByAuthor(String authorId) {
        getAuthorById(authorId);
        return books.values().stream()
                .filter(b -> b.getAuthorId().equals(authorId))
                .sorted(Comparator.comparing(BookEntity::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse createBookForAuthor(String authorId, CreateBookRequest request) {
        AuthorEntity author = authors.get(authorId);
        if (author == null) {
            throw new NoSuchElementException("Author not found: " + authorId);
        }
        CreateBookRequest normalized = new CreateBookRequest(
                request.isbn(),
                request.title(),
                author.getId(),
                author.getName(),
                request.category(),
                request.totalCopies()
        );
        return create(normalized);
    }

    public List<BookResponse> search(String title, String author, String category, Boolean available) {
        return books.values().stream()
                .filter(b -> title == null || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> category == null || b.getCategory().equalsIgnoreCase(category))
                .filter(b -> available == null || (available ? b.getAvailableCopies() > 0 : b.getAvailableCopies() == 0))
                .sorted(Comparator.comparing(BookEntity::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse getById(String id) {
        BookEntity entity = books.get(id);
        if (entity == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        return mapper.toResponse(entity);
    }

    public BookResponse create(CreateBookRequest req) {
        if (req.title() == null || req.title().isBlank()) {
            throw new IllegalArgumentException("Book title is required");
        }
        int copies = req.totalCopies() == null ? 1 : req.totalCopies();
        if (copies < 1) {
            throw new IllegalArgumentException("totalCopies must be >= 1");
        }
        String authorId = (req.authorId() == null || req.authorId().isBlank()) ? "AUTH-1" : req.authorId();
        String authorName = (req.author() == null || req.author().isBlank())
                ? Optional.ofNullable(authors.get(authorId)).map(AuthorEntity::getName).orElse("Unknown Author")
                : req.author();
        String id = "BK-" + bookSeq.incrementAndGet();
        BookEntity entity = new BookEntity(
                id,
                authorId,
                req.isbn(),
                req.title().trim(),
                authorName,
                req.category() == null ? "GENERAL" : req.category().toUpperCase(),
                copies,
                copies,
                Instant.now()
        );
        books.put(id, entity);
        return mapper.toResponse(entity);
    }

    public BookResponse replace(String id, UpdateBookRequest req) {
        BookEntity existing = books.get(id);
        if (existing == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        if (req.totalCopies() != null && req.availableCopies() != null && req.availableCopies() > req.totalCopies()) {
            throw new IllegalArgumentException("availableCopies cannot exceed totalCopies");
        }
        existing.setIsbn(req.isbn());
        existing.setTitle(req.title());
        existing.setAuthor(req.author());
        existing.setCategory(req.category());
        if (req.totalCopies() != null) existing.setTotalCopies(req.totalCopies());
        if (req.availableCopies() != null) existing.setAvailableCopies(req.availableCopies());
        return mapper.toResponse(existing);
    }

    public BookResponse patch(String id, PatchBookRequest req) {
        BookEntity existing = books.get(id);
        if (existing == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        if (req.title() != null && !req.title().isBlank()) {
            existing.setTitle(req.title().trim());
        }
        if (req.category() != null && !req.category().isBlank()) {
            existing.setCategory(req.category().trim().toUpperCase());
        }
        if (req.totalCopies() != null) {
            if (req.totalCopies() < existing.getAvailableCopies()) {
                throw new IllegalArgumentException("totalCopies cannot be less than current availableCopies");
            }
            existing.setTotalCopies(req.totalCopies());
        }
        if (req.availableCopies() != null) {
            if (req.availableCopies() < 0 || req.availableCopies() > existing.getTotalCopies()) {
                throw new IllegalArgumentException("availableCopies must be between 0 and totalCopies");
            }
            existing.setAvailableCopies(req.availableCopies());
        }
        return mapper.toResponse(existing);
    }

    public void delete(String id) {
        BookEntity removed = books.remove(id);
        if (removed == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
    }
}
