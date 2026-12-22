package com.campus.library.books.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
public class AuthorJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 80)
    private String department;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookJpaEntity> books = new ArrayList<>();

    protected AuthorJpaEntity() {}

    public AuthorJpaEntity(String name, String department) {
        this.name = name;
        this.department = department;
    }

    public void addBook(BookJpaEntity book) {
        books.add(book);
        book.setAuthor(this);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public List<BookJpaEntity> getBooks() { return books; }
}
