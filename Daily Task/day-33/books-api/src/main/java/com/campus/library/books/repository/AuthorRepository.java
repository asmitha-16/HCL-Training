package com.campus.library.books.repository;

import com.campus.library.books.entity.AuthorJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<AuthorJpaEntity, Long> {

    @Query("SELECT DISTINCT a FROM AuthorJpaEntity a LEFT JOIN FETCH a.books")
    List<AuthorJpaEntity> findAllWithBooksFetchJoin();
}
