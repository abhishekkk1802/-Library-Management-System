package com.library.factory;

import com.library.model.Book;

public class BookFactory {

    private static final int MIN_PUBLICATION_YEAR = 1000;
    private static final int MAX_PUBLICATION_YEAR = 2100;

    private BookFactory() { /* utility class — no instances */ }

    public static Book createBook(String isbn, String title, String author, int publicationYear) {
        validateIsbn(isbn);
        validateTitle(title);
        validateAuthor(author);
        validateYear(publicationYear);
        return new Book(isbn, title, author, publicationYear);
    }

    // Validation helpers
    private static void validateIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must not be blank.");
        }
    }

    private static void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank.");
        }
    }

    private static void validateAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author must not be blank.");
        }
    }

    private static void validateYear(int year) {
        if (year < MIN_PUBLICATION_YEAR || year > MAX_PUBLICATION_YEAR) {
            throw new IllegalArgumentException(
                    "Publication year must be between " + MIN_PUBLICATION_YEAR
                            + " and " + MAX_PUBLICATION_YEAR + ". Got: " + year);
        }
    }
}
