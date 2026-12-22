package com.campus.library.books.controller;

import com.campus.library.books.dto.BookDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final Map<String, BookResponse> books = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(101);

    public BookController() {
        books.put("BK-101", new BookResponse("BK-101", "978-0134685991", "Effective Java", "Joshua Bloch", "JAVA", 5, 4, Instant.now()));
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> listBooks() {
        return ResponseEntity.ok(books.values().stream().sorted(Comparator.comparing(BookResponse::id)).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(@PathVariable String id) {
        BookResponse book = books.get(id);
        if (book == null) throw new NoSuchElementException("Book not found: " + id);
        return ResponseEntity.ok(book);
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest req) {
        String id = "BK-" + seq.incrementAndGet();
        BookResponse created = new BookResponse(id, req.isbn(), req.title().trim(), req.author().trim(),
                req.category().toUpperCase(), req.totalCopies(), req.totalCopies(), Instant.now());
        books.put(id, created);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable String id, @Valid @RequestBody UpdateBookRequest req) {
        BookResponse existing = books.get(id);
        if (existing == null) throw new NoSuchElementException("Book not found: " + id);
        if (req.availableCopies() > req.totalCopies()) {
            throw new IllegalArgumentException("availableCopies cannot exceed totalCopies");
        }
        BookResponse updated = new BookResponse(id, req.isbn(), req.title().trim(), req.author().trim(),
                req.category().toUpperCase(), req.totalCopies(), req.availableCopies(), existing.createdAt());
        books.put(id, updated);
        return ResponseEntity.ok(updated);
    }
}
