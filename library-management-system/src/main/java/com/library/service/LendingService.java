package com.library.service;

import com.library.enums.BookStatus;
import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.util.LibraryLogger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;


public class LendingService {

    private static final Logger LOGGER = LibraryLogger.getLogger();

    // In-memory store: loanId -> LoanRecord
    private final Map<String, LoanRecord> loans = new HashMap<>();

    private final BookService bookService;
    private final PatronService patronService;

    public LendingService(BookService bookService, PatronService patronService) {
        this.bookService   = bookService;
        this.patronService = patronService;
    }

    // Checkout

    public LoanRecord checkoutBook(String isbn, String patronId) {
        Book book     = bookService.getBookOrThrow(isbn);
        Patron patron = patronService.getPatronOrThrow(patronId);

        if (!book.isAvailable()) {
            throw new IllegalStateException(
                    "Book '" + book.getTitle() + "' is not available (status: " + book.getStatus() + ")");
        }

        LoanRecord record = new LoanRecord(UUID.randomUUID().toString(), isbn, patronId, LocalDate.now());

        loans.put(record.getLoanId(), record);
        book.setStatus(BookStatus.BORROWED);
        patron.addLoanRecord(record);

        LOGGER.info("Checked out: '" + book.getTitle() + "' to " + patron.getName()
                + " — due " + record.getDueDate());
        return record;
    }

    // Return

    public LoanRecord returnBook(String isbn) {
        Book book = bookService.getBookOrThrow(isbn);

        LoanRecord record = loans.values().stream()
                .filter(r -> r.getBookIsbn().equals(isbn) && r.isActive())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No active loan found for ISBN: " + isbn));

        Patron patron = patronService.getPatronOrThrow(record.getPatronId());

        record.markReturned(LocalDate.now());
        book.setStatus(BookStatus.AVAILABLE);

        LOGGER.info("Returned: '" + book.getTitle() + "' by " + patron.getName());
        return record;
    }

    // Inventory queries (Requirement 4)

    /** All loans where the book is still out. */
    public List<LoanRecord> getActiveLoans() {
        return loans.values().stream()
                .filter(LoanRecord::isActive)
                .collect(Collectors.toList());
    }

    /** Full loan history for one patron. */
    public List<LoanRecord> getLoanHistoryForPatron(String patronId) {
        return loans.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    /** Every loan record regardless of status. */
    public List<LoanRecord> getAllLoans() {
        return new ArrayList<>(loans.values());
    }
}
