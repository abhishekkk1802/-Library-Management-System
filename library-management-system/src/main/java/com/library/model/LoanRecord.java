package com.library.model;

import com.library.enums.LoanStatus;

import java.time.LocalDate;
import java.util.Objects;

public class LoanRecord {

    private final String loanId;
    private final String bookIsbn;
    private final String patronId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;

    private LocalDate returnDate;
    private LoanStatus status;

    // Default loan period in days
    public static final int DEFAULT_LOAN_DAYS = 14;

    public LoanRecord(String loanId, String bookIsbn, String patronId, LocalDate checkoutDate) {
        Objects.requireNonNull(loanId, "Loan ID cannot be null");
        Objects.requireNonNull(bookIsbn, "Book ISBN cannot be null");
        Objects.requireNonNull(patronId, "Patron ID cannot be null");
        Objects.requireNonNull(checkoutDate, "Checkout date cannot be null");

        this.loanId = loanId;
        this.bookIsbn = bookIsbn;
        this.patronId = patronId;
        this.checkoutDate = checkoutDate;
        this.dueDate = checkoutDate.plusDays(DEFAULT_LOAN_DAYS);
        this.status = LoanStatus.ACTIVE;
    }

    // --- Getters ---

    public String getLoanId() { return loanId; }
    public String getBookIsbn() { return bookIsbn; }
    public String getPatronId() { return patronId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }

    // --- State transitions ---
    public void markReturned(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Return date cannot be null");
        this.returnDate = returnDate;
        this.status = LoanStatus.RETURNED;
    }

    public void markOverdue() {
        if (this.status == LoanStatus.ACTIVE) {
            this.status = LoanStatus.OVERDUE;
        }
    }

    public boolean isActive() {
        return this.status == LoanStatus.ACTIVE || this.status == LoanStatus.OVERDUE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LoanRecord)) return false;
        LoanRecord that = (LoanRecord) o;
        return loanId.equals(that.loanId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId);
    }

    @Override
    public String toString() {
        return String.format(
                "LoanRecord{loanId='%s', bookIsbn='%s', patronId='%s', checkoutDate=%s, dueDate=%s, returnDate=%s, status=%s}",
                loanId, bookIsbn, patronId, checkoutDate, dueDate, returnDate, status);
    }
}
