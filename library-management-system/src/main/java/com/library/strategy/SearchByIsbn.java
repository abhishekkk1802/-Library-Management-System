package com.library.strategy;

import com.library.model.Book;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete Strategy: searches books by exact ISBN match.
 */
public class SearchByIsbn implements SearchStrategy {

    @Override
    public List<Book> search(List<Book> books, String keyword) {
        if (keyword == null || keyword.isBlank()) return books;
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(keyword.trim()))
                .collect(Collectors.toList());
    }
}
