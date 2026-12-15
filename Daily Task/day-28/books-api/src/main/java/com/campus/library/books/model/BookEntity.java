package com.campus.library.books.model;

import java.time.Instant;

/**
 * Internal domain entity (separated from REST API DTO records).
 */
public class BookEntity {
    private String id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;
    private String internalShelfSecret;
    private Instant createdAt;

    public BookEntity(String id, String isbn, String title, String author, String category,
                      int totalCopies, int availableCopies, String internalShelfSecret, Instant createdAt) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.internalShelfSecret = internalShelfSecret;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public String getInternalShelfSecret() { return internalShelfSecret; }
    public Instant getCreatedAt() { return createdAt; }

    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
}
