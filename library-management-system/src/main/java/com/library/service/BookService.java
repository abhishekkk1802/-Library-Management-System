package com.library.service;

import com.library.enums.BookStatus;
import com.library.model.Book;
import com.library.strategy.SearchStrategy;
import com.library.util.LibraryLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Manages all book-related operations.
 * Books are stored directly in a HashMap keyed by ISBN.
 */
public class BookService {

    private static final Logger LOGGER = LibraryLogger.getLogger();

    // In-memory store: ISBN -> Book
    private final Map<String, Book> books = new HashMap<>();

    // Add / Remove / Update
    public void addBook(Book book) {
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException("Book with ISBN " + book.getIsbn() + " already exists.");
        }
        books.put(book.getIsbn(), book);
        LOGGER.info("Book added: " + book);
    }

    public void removeBook(String isbn) {
        Book book = getBookOrThrow(isbn);
        if (book.getStatus() == BookStatus.BORROWED) {
            throw new IllegalArgumentException("Cannot remove a book that is currently borrowed: " + isbn);
        }
        books.remove(isbn);
        LOGGER.info("Book removed: " + isbn);
    }

    /**
     * Updates mutable fields. Pass null for any field you do not want to change.
     */
    public void updateBook(String isbn, String newTitle, String newAuthor, Integer newYear) {
        Book book = getBookOrThrow(isbn);
        if (newTitle != null && !newTitle.isBlank())  book.setTitle(newTitle);
        if (newAuthor != null && !newAuthor.isBlank()) book.setAuthor(newAuthor);
        if (newYear != null)                           book.setPublicationYear(newYear);
        LOGGER.info("Book updated: " + book);
    }

    // Search (Strategy pattern)

    public List<Book> searchBooks(SearchStrategy strategy, String keyword) {
        return strategy.search(new ArrayList<>(books.values()), keyword);
    }

    // Queries

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    // Package-level helper used by LendingService

    Book getBookOrThrow(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalStateException("Book not found with ISBN: " + isbn);
        }
        return book;
    }
}
