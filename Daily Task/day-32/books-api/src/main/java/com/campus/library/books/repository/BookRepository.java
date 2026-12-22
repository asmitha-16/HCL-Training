package com.campus.library.books.repository;

import com.campus.library.books.entity.BookJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<BookJpaEntity, Long> {

    List<BookJpaEntity> findByAuthorContainingIgnoreCase(String author);

    List<BookJpaEntity> findByCategoryIgnoreCase(String category);

    @Query("SELECT b FROM BookJpaEntity b WHERE b.availableCopies > 0 AND LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<BookJpaEntity> searchAvailableByTitle(@Param("keyword") String keyword);
}
