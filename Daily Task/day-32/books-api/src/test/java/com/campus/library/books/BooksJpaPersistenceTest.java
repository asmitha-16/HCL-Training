package com.campus.library.books;

import com.campus.library.books.entity.BookJpaEntity;
import com.campus.library.books.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BooksJpaPersistenceTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void flywaySeededBooksAndDerivedAndJpqlQueriesWork() {
        List<BookJpaEntity> blochBooks = bookRepository.findByAuthorContainingIgnoreCase("bloch");
        assertEquals(2, blochBooks.size());

        List<BookJpaEntity> availableJava = bookRepository.searchAvailableByTitle("java");
        assertTrue(availableJava.size() >= 2);

        BookJpaEntity saved = bookRepository.save(
                new BookJpaEntity("978-0132350884", "Clean Code", "Robert Martin", "CLEAN_CODE", 4, 4)
        );
        assertNotNull(saved.getId());
        assertEquals(4, bookRepository.count());
    }
}
