package com.campus.library.books.service;

import com.campus.library.books.entity.BookJpaEntity;
import com.campus.library.books.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class LibraryBorrowService {

    private final BookRepository bookRepository;

    public LibraryBorrowService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public BookJpaEntity borrowBook(Long bookId, boolean simulateAuditFailure) {
        BookJpaEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available for " + book.getTitle());
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(book);

        if (simulateAuditFailure) {
            throw new IllegalStateException("Simulated downstream audit write failure — rolling back borrow!");
        }
        return book;
    }
}
