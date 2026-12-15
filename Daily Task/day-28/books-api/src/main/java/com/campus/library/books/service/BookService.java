package com.campus.library.books.service;

import com.campus.library.books.dto.BookDtos.*;
import com.campus.library.books.mapper.BookMapper;
import com.campus.library.books.model.BookEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BookService {

    private final Map<String, BookEntity> store = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(100);
    private final BookMapper mapper;

    public BookService(BookMapper mapper) {
        this.mapper = mapper;
        seedDefaults();
    }

    private void seedDefaults() {
        store.put("BK-101", new BookEntity("BK-101", "978-0134685991", "Effective Java", "Joshua Bloch", "JAVA", 5, 3, "SHELF-A1", Instant.now()));
        store.put("BK-102", new BookEntity("BK-102", "978-0132350884", "Clean Code", "Robert C. Martin", "SOFTWARE", 4, 4, "SHELF-A2", Instant.now()));
        store.put("BK-103", new BookEntity("BK-103", "978-0321573513", "Algorithms 4th Edition", "Robert Sedgewick", "ALGORITHMS", 6, 0, "SHELF-B1", Instant.now()));
    }

    public List<BookResponse> search(String title, String author, String category, Boolean available) {
        return store.values().stream()
                .filter(b -> title == null || title.isBlank() || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || author.isBlank() || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> category == null || category.isBlank() || b.getCategory().equalsIgnoreCase(category))
                .filter(b -> available == null || (!available || b.getAvailableCopies() > 0))
                .sorted(Comparator.comparing(BookEntity::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse getById(String id) {
        BookEntity entity = store.get(id);
        if (entity == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        return mapper.toResponse(entity);
    }

    public BookResponse create(CreateBookRequest req) {
        if (req.isbn() == null || req.isbn().isBlank() || req.title() == null || req.title().isBlank() || req.author() == null || req.author().isBlank()) {
            throw new IllegalArgumentException("isbn, title, and author are required");
        }
        if (req.totalCopies() != null && req.totalCopies() < 1) {
            throw new IllegalArgumentException("totalCopies must be >= 1");
        }
        boolean duplicateIsbn = store.values().stream().anyMatch(b -> b.getIsbn().equalsIgnoreCase(req.isbn().trim()));
        if (duplicateIsbn) {
            throw new IllegalStateException("Book with ISBN already exists: " + req.isbn());
        }
        String id = "BK-" + seq.incrementAndGet();
        BookEntity entity = mapper.toEntity(id, req);
        store.put(id, entity);
        return mapper.toResponse(entity);
    }

    public BookResponse replace(String id, UpdateBookRequest req) {
        BookEntity entity = store.get(id);
        if (entity == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        if (req.title() == null || req.title().isBlank() || req.author() == null || req.author().isBlank() || req.isbn() == null || req.isbn().isBlank()) {
            throw new IllegalArgumentException("isbn, title, and author are required for PUT");
        }
        int total = req.totalCopies() != null ? req.totalCopies() : entity.getTotalCopies();
        int avail = req.availableCopies() != null ? req.availableCopies() : total;
        if (total < 0 || avail < 0 || avail > total) {
            throw new IllegalArgumentException("Invalid copies count");
        }
        entity.setIsbn(req.isbn().trim());
        entity.setTitle(req.title().trim());
        entity.setAuthor(req.author().trim());
        entity.setCategory(req.category() != null ? req.category().trim() : entity.getCategory());
        entity.setTotalCopies(total);
        entity.setAvailableCopies(avail);
        return mapper.toResponse(entity);
    }

    public BookResponse patch(String id, PatchBookRequest req) {
        BookEntity entity = store.get(id);
        if (entity == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
        if (req.title() != null && !req.title().isBlank()) entity.setTitle(req.title().trim());
        if (req.category() != null && !req.category().isBlank()) entity.setCategory(req.category().trim());
        if (req.availableCopies() != null) {
            if (req.availableCopies() < 0 || req.availableCopies() > entity.getTotalCopies()) {
                throw new IllegalArgumentException("availableCopies out of bounds");
            }
            entity.setAvailableCopies(req.availableCopies());
        }
        return mapper.toResponse(entity);
    }

    public void delete(String id) {
        BookEntity removed = store.remove(id);
        if (removed == null) {
            throw new NoSuchElementException("Book not found: " + id);
        }
    }
}
