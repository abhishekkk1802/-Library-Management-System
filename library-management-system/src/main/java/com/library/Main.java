package com.library;

import com.library.facade.LibraryManager;
import com.library.factory.BookFactory;
import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.strategy.SearchByAuthor;
import com.library.strategy.SearchByIsbn;
import com.library.strategy.SearchByTitle;

import java.util.List;

/**
 * Entry point — demonstrates every core requirement of the Library Management System.
 */
public class Main {

    public static void main(String[] args) {

        LibraryManager library = new LibraryManager();
        
        // Requirement 1 — Add books
        separator("1. BOOK MANAGEMENT — Adding books");

        Book b1 = BookFactory.createBook("978-0-13-468599-1", "Clean Code",               "Robert C. Martin", 2008);
        Book b2 = BookFactory.createBook("978-0-13-235088-4", "The Pragmatic Programmer", "Andrew Hunt",      1999);
        Book b3 = BookFactory.createBook("978-0-596-51774-8", "Head First Design Patterns","Eric Freeman",    2004);
        Book b4 = BookFactory.createBook("978-0-13-110362-7", "The C Programming Language","Brian Kernighan", 1978);

        library.addBook(b1);
        library.addBook(b2);
        library.addBook(b3);
        library.addBook(b4);
        printBooks("All books:", library.getAllBooks());
        
        // Requirement 2 — Add patrons
        separator("2. PATRON MANAGEMENT — Registering patrons");

        Patron p1 = new Patron("P001", "Alice Johnson", "alice@example.com", "555-0101");
        Patron p2 = new Patron("P002", "Bob Smith",     "bob@example.com",   "555-0102");

        library.registerPatron(p1);
        library.registerPatron(p2);
        library.getAllPatrons().forEach(p -> System.out.println("  " + p));

 
        // Requirement 1 — Search books by title / author / ISBN
        separator("3. BOOK MANAGEMENT — Search");

        System.out.println("By title 'code':");
        library.searchBooks(new SearchByTitle(), "code")
               .forEach(b -> System.out.println("  " + b));

        System.out.println("By author 'Hunt':");
        library.searchBooks(new SearchByAuthor(), "Hunt")
               .forEach(b -> System.out.println("  " + b));

        System.out.println("By ISBN '978-0-596-51774-8':");
        library.searchBooks(new SearchByIsbn(), "978-0-596-51774-8")
               .forEach(b -> System.out.println("  " + b));
        
        // Requirement 3 — Checkout books
        separator("4. LENDING — Checkout");

        LoanRecord loan1 = library.checkoutBook("978-0-13-468599-1", "P001");
        LoanRecord loan2 = library.checkoutBook("978-0-13-235088-4", "P002");
        System.out.println("Loan 1: " + loan1);
        System.out.println("Loan 2: " + loan2);
        
        // Requirement 4 — Inventory: see what is currently borrowed
        separator("5. INVENTORY — Active loans (currently borrowed)");
        library.getActiveLoans().forEach(r -> System.out.println("  " + r));

        printBooks("\nAll books with current status:", library.getAllBooks());

        // Requirement 3 — Guard: cannot borrow an already-borrowed book
        separator("6. LENDING — Attempt double-checkout (expect error)");
        try {
            library.checkoutBook("978-0-13-468599-1", "P002");
        } catch (IllegalStateException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }

        // Requirement 3 — Return a book
        separator("7. LENDING — Return a book");
        LoanRecord returned = library.returnBook("978-0-13-468599-1");
        System.out.println("Returned: " + returned);
        library.findBookByIsbn("978-0-13-468599-1")
               .ifPresent(b -> System.out.println("Book status after return: " + b.getStatus()));

        // Requirement 1 — Update a book
        // Requirement 2 — Update a patron
        separator("8. UPDATES — Book and patron info");
        library.updateBook("978-0-13-468599-1", "Clean Code: A Handbook", null, null);
        library.findBookByIsbn("978-0-13-468599-1")
               .ifPresent(b -> System.out.println("Updated book: " + b));

        library.updatePatron("P001", null, "alice.updated@example.com", "555-9999");
        library.findPatronById("P001")
               .ifPresent(p -> System.out.println("Updated patron: " + p));

         
        // Requirement 1 — Remove a book
         
        separator("9. BOOK MANAGEMENT — Remove a book");
        library.removeBook("978-0-13-110362-7");
        printBooks("Books after removal:", library.getAllBooks());

         
        // Requirement 2 — Patron borrowing history
        separator("10. PATRON MANAGEMENT — Borrowing history");
        List<LoanRecord> history = library.getLoanHistoryForPatron("P001");
        System.out.println("Alice's borrowing history:");
        history.forEach(r -> System.out.println("  " + r));

         
        // Factory validation demo
        separator("11. BOOK FACTORY — Invalid input rejected");
        try {
            BookFactory.createBook("", "Bad Book", "Author", 2020);
        } catch (IllegalArgumentException e) {
            System.out.println("Blank ISBN rejected: " + e.getMessage());
        }
        try {
            BookFactory.createBook("ISBN-X", "Future", "Author", 3000);
        } catch (IllegalArgumentException e) {
            System.out.println("Bad year rejected: " + e.getMessage());
        }

        separator("DONE");
    }

    // Helpers
    private static void separator(String title) {
        System.out.println("\n========================================");
        System.out.println(" " + title);
        System.out.println("========================================");
    }

    private static void printBooks(String header, List<Book> books) {
        System.out.println(header);
        books.forEach(b -> System.out.println("  " + b));
    }
}
