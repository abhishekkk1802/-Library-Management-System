package com.library.strategy;

import com.library.model.Book;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: searches books by author name (case-insensitive, partial match).
 */
public class SearchByAuthor implements SearchStrategy {

    @Override
    public List<Book> search(List<Book> books, String keyword) {
        if (keyword == null || keyword.isBlank()) return books;
        String lower = keyword.toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}
