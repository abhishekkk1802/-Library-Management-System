package com.library.strategy;

import com.library.model.Book;

import java.util.List;

/**
 * Strategy interface for book search.
 * Encapsulates a search algorithm so that it can be swapped at runtime
 * without changing the BookService (OCP).
 */
public interface SearchStrategy {

    List<Book> search(List<Book> books, String keyword);
}
