package com.campus.library.books.controller;

import com.campus.library.books.dto.BookDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Tag(name = "Books", description = "School Library book catalog CRUD endpoints")
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final Map<String, BookResponse> books = new ConcurrentHashMap<>();
    private final AtomicInteger seq = new AtomicInteger(101);

    public BookController() {
        books.put("BK-101", new BookResponse("BK-101", "978-0134685991", "Effective Java", "Joshua Bloch", "JAVA", 5, 4, Instant.now()));
    }

    @Operation(summary = "List all library books", description = "Returns all cataloged books sorted by ID.")
    @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    @GetMapping
    public ResponseEntity<List<BookResponse>> listBooks() {
        return ResponseEntity.ok(books.values().stream().sorted(Comparator.comparing(BookResponse::id)).toList());
    }

    @Operation(summary = "Get a book by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(@Parameter(description = "Book ID", example = "BK-101") @PathVariable String id) {
        BookResponse book = books.get(id);
        if (book == null) throw new NoSuchElementException("Book not found: " + id);
        return ResponseEntity.ok(book);
    }

    @Operation(summary = "Create a new book")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created with Location header"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest req) {
        String id = "BK-" + seq.incrementAndGet();
        BookResponse created = new BookResponse(id, req.isbn(), req.title(), req.author(), req.category(), req.totalCopies(), req.totalCopies(), Instant.now());
        books.put(id, created);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Delete a book by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        if (books.remove(id) == null) throw new NoSuchElementException("Book not found: " + id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
