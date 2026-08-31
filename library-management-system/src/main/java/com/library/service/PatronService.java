package com.library.service;

import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.util.LibraryLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Manages all patron-related operations.
 * Patrons are stored directly in a HashMap keyed by patron ID.
 */
public class PatronService {

    private static final Logger LOGGER = LibraryLogger.getLogger();

    // In-memory store: patronId -> Patron
    private final Map<String, Patron> patrons = new HashMap<>();

    // Add / Update

    public void registerPatron(Patron patron) {
        if (patrons.containsKey(patron.getPatronId())) {
            throw new IllegalArgumentException("Patron ID already registered: " + patron.getPatronId());
        }
        boolean emailTaken = patrons.values().stream()
                .anyMatch(p -> p.getEmail().equalsIgnoreCase(patron.getEmail()));
        if (emailTaken) {
            throw new IllegalArgumentException("Email already registered: " + patron.getEmail());
        }
        patrons.put(patron.getPatronId(), patron);
        LOGGER.info("Patron registered: " + patron);
    }

    /**
     * Updates mutable fields. Pass null for any field you do not want to change.
     */
    public void updatePatron(String patronId, String newName, String newEmail, String newPhone) {
        Patron patron = getPatronOrThrow(patronId);
        if (newName != null && !newName.isBlank())   patron.setName(newName);
        if (newEmail != null && !newEmail.isBlank()) patron.setEmail(newEmail);
        if (newPhone != null)                        patron.setPhone(newPhone);
        LOGGER.info("Patron updated: " + patron);
    }

    // Queries

    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    public Optional<Patron> findByEmail(String email) {
        return patrons.values().stream()
                .filter(p -> p.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public List<Patron> getAllPatrons() {
        return new ArrayList<>(patrons.values());
    }

    // Borrowing history (Requirement 2)
    public List<LoanRecord> getBorrowingHistory(String patronId) {
        return getPatronOrThrow(patronId).getBorrowingHistory();
    }

    // Package-level helper used by LendingService

    Patron getPatronOrThrow(String patronId) {
        Patron patron = patrons.get(patronId);
        if (patron == null) {
            throw new IllegalStateException("Patron not found with ID: " + patronId);
        }
        return patron;
    }
}
