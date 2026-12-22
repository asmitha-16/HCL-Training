package com.campus.library.books;

import com.campus.library.books.entity.AuthorJpaEntity;
import com.campus.library.books.entity.BookJpaEntity;
import com.campus.library.books.repository.AuthorRepository;
import com.campus.library.books.repository.BookRepository;
import com.campus.library.books.service.LibraryBorrowService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BooksPart2Test {

    @Autowired private AuthorRepository authorRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private LibraryBorrowService borrowService;
    @Autowired private EntityManagerFactory emf;

    private Long sampleBookId;

    @BeforeEach
    void setup() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();

        AuthorJpaEntity a1 = new AuthorJpaEntity("Joshua Bloch", "Computer Science");
        a1.addBook(new BookJpaEntity("978-0134685991", "Effective Java", 3));
        a1.addBook(new BookJpaEntity("978-0321336781", "Java Puzzlers", 2));

        AuthorJpaEntity a2 = new AuthorJpaEntity("Craig Walls", "Software Engineering");
        a2.addBook(new BookJpaEntity("978-1617297571", "Spring in Action", 4));

        authorRepository.saveAll(List.of(a1, a2));
        sampleBookId = bookRepository.findAll().get(0).getId();
    }

    @Test
    void fetchJoinEliminatesNPlusOneAndPaginationWorks() {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<AuthorJpaEntity> authors = authorRepository.findAllWithBooksFetchJoin();
        assertEquals(2, authors.size());
        int totalBooks = authors.stream().mapToInt(a -> a.getBooks().size()).sum();
        assertEquals(3, totalBooks);
        assertEquals(1, stats.getPrepareStatementCount(), "JOIN FETCH must execute exactly 1 SQL statement");

        Page<BookJpaEntity> page = bookRepository.findAllWithAuthor(PageRequest.of(0, 2, Sort.by("title").ascending()));
        assertEquals(2, page.getContent().size());
        assertEquals(3, page.getTotalElements());
    }

    @Test
    void transactionalBorrowRollsBackAndOptimisticLockDetectsConflict() {
        int before = bookRepository.findById(sampleBookId).orElseThrow().getAvailableCopies();
        assertThrows(IllegalStateException.class, () -> borrowService.borrowBook(sampleBookId, true));
        assertEquals(before, bookRepository.findById(sampleBookId).orElseThrow().getAvailableCopies());

        BookJpaEntity copy1 = bookRepository.findById(sampleBookId).orElseThrow();
        BookJpaEntity copy2 = bookRepository.findById(sampleBookId).orElseThrow();

        copy1.setAvailableCopies(copy1.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(copy1);

        copy2.setAvailableCopies(copy2.getAvailableCopies() - 1);
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> bookRepository.saveAndFlush(copy2));
    }
}
