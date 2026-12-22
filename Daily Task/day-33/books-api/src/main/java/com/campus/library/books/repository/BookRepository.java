package com.campus.library.books.repository;

import com.campus.library.books.entity.BookJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookRepository extends JpaRepository<BookJpaEntity, Long> {

    @Query(
            value = "SELECT b FROM BookJpaEntity b JOIN FETCH b.author",
            countQuery = "SELECT COUNT(b) FROM BookJpaEntity b"
    )
    Page<BookJpaEntity> findAllWithAuthor(Pageable pageable);
}
