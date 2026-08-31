package com.library.facade;

import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.service.BookService;
import com.library.service.LendingService;
import com.library.service.PatronService;
import com.library.strategy.SearchStrategy;

import java.util.List;
import java.util.Optional;

/**
 * Facade: single entry point to the Library Management System.
 * Wires the three services together; each service owns its own in-memory store.
 */
public class LibraryManager {

    private final BookService    bookService;
    private final PatronService  patronService;
    private final LendingService lendingService;

    public LibraryManager() {
        bookService    = new BookService();
        patronService  = new PatronService();
        lendingService = new LendingService(bookService, patronService);
    }

    // Book Management

    public void addBook(Book book) {
        bookService.addBook(book);
    }

    public void removeBook(String isbn) {
        bookService.removeBook(isbn);
    }

    /** Pass null for any field you do not want to change. */
    public void updateBook(String isbn, String newTitle, String newAuthor, Integer newYear) {
        bookService.updateBook(isbn, newTitle, newAuthor, newYear);
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return bookService.findByIsbn(isbn);
    }

    public List<Book> searchBooks(SearchStrategy strategy, String keyword) {
        return bookService.searchBooks(strategy, keyword);
    }

    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    // Patron Management

    public void registerPatron(Patron patron) {
        patronService.registerPatron(patron);
    }

    /** Pass null for any field you do not want to change. */
    public void updatePatron(String patronId, String newName, String newEmail, String newPhone) {
        patronService.updatePatron(patronId, newName, newEmail, newPhone);
    }

    public Optional<Patron> findPatronById(String patronId) {
        return patronService.findById(patronId);
    }

    public List<Patron> getAllPatrons() {
        return patronService.getAllPatrons();
    }

    public List<LoanRecord> getBorrowingHistory(String patronId) {
        return patronService.getBorrowingHistory(patronId);
    }

    // Lending Process
    public LoanRecord checkoutBook(String isbn, String patronId) {
        return lendingService.checkoutBook(isbn, patronId);
    }

    public LoanRecord returnBook(String isbn) {
        return lendingService.returnBook(isbn);
    }

    // Inventory Management
    public List<LoanRecord> getActiveLoans() {
        return lendingService.getActiveLoans();
    }

    public List<LoanRecord> getLoanHistoryForPatron(String patronId) {
        return lendingService.getLoanHistoryForPatron(patronId);
    }

    public List<LoanRecord> getAllLoans() {
        return lendingService.getAllLoans();
    }
}
