package com.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patron {

    private final String patronId;   // immutable identifier
    private String name;
    private String email;
    private String phone;

    // Full history of all loans — active and returned
    private final List<LoanRecord> borrowingHistory;

    public Patron(String patronId, String name, String email, String phone) {
        if (patronId == null || patronId.isBlank()) throw new IllegalArgumentException("Patron ID cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be blank");

        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowingHistory = new ArrayList<>();
    }

    // --- Getters ---

    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    /** Returns an unmodifiable view of the patron's full borrowing history. */
    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    // --- Setters ---

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.name = name;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be blank");
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // --- Borrowing history management ---

    public void addLoanRecord(LoanRecord record) {
        Objects.requireNonNull(record, "LoanRecord cannot be null");
        borrowingHistory.add(record);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        Patron patron = (Patron) o;
        return patronId.equals(patron.patronId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patronId);
    }

    @Override
    public String toString() {
        return String.format("Patron{id='%s', name='%s', email='%s', phone='%s'}",
                patronId, name, email, phone);
    }
}
