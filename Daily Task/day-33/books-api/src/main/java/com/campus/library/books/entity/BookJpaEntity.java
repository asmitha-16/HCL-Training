package com.campus.library.books.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class BookJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorJpaEntity author;

    protected BookJpaEntity() {}

    public BookJpaEntity(String isbn, String title, int availableCopies) {
        this.isbn = isbn;
        this.title = title;
        this.availableCopies = availableCopies;
    }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
    public Long getVersion() { return version; }
    public AuthorJpaEntity getAuthor() { return author; }
    public void setAuthor(AuthorJpaEntity author) { this.author = author; }
}
