package com.campus.library.books.controller;

import com.campus.library.books.entity.BookJpaEntity;
import com.campus.library.books.repository.BookRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    public record CreateBookRequest(
            @NotBlank String isbn,
            @NotBlank String title,
            @NotBlank String author,
            @NotBlank String category,
            @Positive int totalCopies
    ) {}

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<BookJpaEntity>> listBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String availableKeyword
    ) {
        if (author != null && !author.isBlank()) {
            return ResponseEntity.ok(repository.findByAuthorContainingIgnoreCase(author));
        }
        if (availableKeyword != null && !availableKeyword.isBlank()) {
            return ResponseEntity.ok(repository.searchAvailableByTitle(availableKeyword));
        }
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    public ResponseEntity<BookJpaEntity> createBook(@Valid @RequestBody CreateBookRequest req) {
        BookJpaEntity saved = repository.save(
                new BookJpaEntity(req.isbn(), req.title(), req.author(), req.category().toUpperCase(), req.totalCopies(), req.totalCopies())
        );
        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(loc).body(saved);
    }
}
