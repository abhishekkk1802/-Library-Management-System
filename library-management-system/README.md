# Library Management System

A pure Java, in-memory Library Management System. No Spring, no database, no external dependencies — just plain Java classes.

---

## How to Run

### Prerequisites
- JDK 11 or later

### Compile & Run

```bash
# from the project root
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out com.library.Main
```

---

## Project Structure

```
src/main/java/com/library/
│
├── Main.java                        # Entry point / demo
│
├── enums/
│   ├── BookStatus.java              # AVAILABLE, BORROWED
│   └── LoanStatus.java              # ACTIVE, RETURNED
│
├── model/
│   ├── Book.java                    # ISBN, title, author, publication year, status
│   ├── Patron.java                  # patronId, name, email, phone, borrowing history
│   └── LoanRecord.java              # Single borrow transaction; 14-day loan period
│
├── factory/
│   └── BookFactory.java             # Validates and creates Book instances
│
├── strategy/
│   ├── SearchStrategy.java          # Interface for search algorithms
│   ├── SearchByTitle.java           # Partial, case-insensitive title search
│   ├── SearchByAuthor.java          # Partial, case-insensitive author search
│   └── SearchByIsbn.java            # Exact ISBN match
│
├── service/
│   ├── BookService.java             # Add / remove / update / search — stores books in HashMap
│   ├── PatronService.java           # Register / update / lookup — stores patrons in HashMap
│   └── LendingService.java          # Checkout / return — stores loans in HashMap
│
├── facade/
│   └── LibraryManager.java          # Single entry point; wires all services together
│
└── util/
    └── LibraryLogger.java           # Centralised java.util.logging configuration
```

---

## Class Diagram

```
                    ┌──────────────────────────────────────────────────┐
                    │                  <<facade>>                      │
                    │                LibraryManager                    │
                    │  + addBook / removeBook / updateBook             │
                    │  + searchBooks / findBookByIsbn / getAllBooks     │
                    │  + registerPatron / updatePatron                 │
                    │  + findPatronById / getAllPatrons                 │
                    │  + getBorrowingHistory                           │
                    │  + checkoutBook / returnBook                     │
                    │  + getActiveLoans / getAllLoans                   │
                    └───────────┬─────────────┬──────────────┘
                                │             │              │
                                ▼             ▼              ▼
                    ┌─────────────┐  ┌──────────────┐  ┌───────────────┐
                    │ BookService │  │PatronService │  │LendingService │
                    │             │  │              │  │               │
                    │ HashMap     │  │ HashMap      │  │ HashMap       │
                    │ <ISBN,Book> │  │ <ID,Patron>  │  │ <ID,Loan>     │
                    └──────┬──────┘  └──────┬───────┘  └───────┬───────┘
                           │               │                   │
                           ▼               ▼                   ▼
                    ┌────────────────────────────────────────────────┐
                    │                  MODEL LAYER                   │
                    │                                                │
                    │  Book                  Patron                  │
                    │  - isbn (final)        - patronId (final)      │
                    │  - title               - name                  │
                    │  - author              - email                 │
                    │  - publicationYear     - phone                 │
                    │  - status: BookStatus  - borrowingHistory      │
                    │                          List<LoanRecord>      │
                    │                                                │
                    │  LoanRecord                                    │
                    │  - loanId (final)                              │
                    │  - bookIsbn (final)                            │
                    │  - patronId (final)                            │
                    │  - checkoutDate (final)                        │
                    │  - dueDate (checkoutDate + 14 days)            │
                    │  - returnDate                                  │
                    │  - status: LoanStatus                          │
                    └────────────────────────────────────────────────┘


FACTORY PATTERN
┌─────────────────┐
│   BookFactory   │──creates──▶  Book
│                 │
│ + createBook()  │  Validates: non-blank ISBN / title / author,
└─────────────────┘             publication year between 1000–2100


STRATEGY PATTERN
┌─────────────────┐
│   BookService   │──uses──▶  <<interface>> SearchStrategy
└─────────────────┘                + search(books, keyword)
                                          │
                          ┌───────────────┼───────────────┐
                          │               │               │
                    SearchByTitle  SearchByAuthor  SearchByIsbn
```

---

## OOP Principles

| Principle | Where applied |
|-----------|---------------|
| **Encapsulation** | All model fields are private. `isbn`, `patronId`, and `loanId` are `final` — they cannot change after creation. Borrowing history on `Patron` is exposed only as an unmodifiable list. |
| **Abstraction** | `SearchStrategy` is a pure interface. Services expose clean public methods and hide their internal `HashMap` stores. |
| **Polymorphism** | `SearchByTitle`, `SearchByAuthor`, and `SearchByIsbn` all implement `SearchStrategy` and are fully interchangeable at the call site. |

---

## SOLID Principles

| Principle | Where applied |
|-----------|---------------|
| **SRP** | `BookService` handles only book logic. `PatronService` handles only patron logic. `LendingService` handles only lending logic. |
| **OCP** | New search types can be added by creating a new `SearchStrategy` implementation — `BookService` never needs to change. |
| **LSP** | All three `SearchStrategy` implementations honour the same contract and are fully substitutable. |
| **ISP** | Each service exposes only the methods relevant to its domain. |
| **DIP** | `LendingService` receives `BookService` and `PatronService` through its constructor rather than creating them internally. |

---

## Design Patterns

| Pattern | Classes | Purpose |
|---------|---------|---------|
| **Factory** | `BookFactory` | Centralises `Book` creation and enforces validation rules (non-blank fields, valid year) in one place. |
| **Strategy** | `SearchStrategy`, `SearchByTitle`, `SearchByAuthor`, `SearchByIsbn` | Lets the caller pick a search algorithm at runtime without changing `BookService`. |
| **Facade** | `LibraryManager` | Provides a single, simple entry point over all services. `Main` only ever talks to `LibraryManager`. |

---

## Business Rules

- A book can only be checked out when its status is `AVAILABLE`.
- Returning a book sets its status back to `AVAILABLE`.
- Default loan period is **14 days**.
- A patron's full borrowing history (active and returned) is tracked on the `Patron` object.
- Duplicate ISBN or patron ID/email registrations are rejected.
- A currently borrowed book cannot be removed from the inventory.
