package com.library.model;

import com.library.enums.BookStatus;

import java.util.Objects;

/**
 * Represents a book in the library inventory.
 * Encapsulates all book-related attributes and enforces validation.
 */
public class Book {

    private final String isbn;       // immutable identifier
    private String title;
    private String author;
    private int publicationYear;
    private BookStatus status;

    public Book(String isbn, String title, String author, int publicationYear) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN cannot be blank");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be blank");

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.status = BookStatus.AVAILABLE;
    }

    // --- Getters ---

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public BookStatus getStatus() { return status; }

    // --- Setters (mutable fields only) ---

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be blank");
        this.title = title;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Author cannot be blank");
        this.author = author;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public void setStatus(BookStatus status) {
        Objects.requireNonNull(status, "Status cannot be null");
        this.status = status;
    }

    public boolean isAvailable() {
        return this.status == BookStatus.AVAILABLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', year=%d, status=%s}",
                isbn, title, author, publicationYear, status);
    }
}
