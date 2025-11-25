import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import exceptions.BookNotAvailableException;
import exceptions.BookNotFoundException;
import exceptions.LoanLimitExceededException;
import exceptions.MemberNotFoundException;
import exceptions.LibraryException;
import models.Book;
import models.Loan;
import models.Member;

// ============= Library Management System =============
class LibraryManagementSystem {
    private Map<String, Book> books;
    private Map<String, Member> members;
    private Map<String, Loan> loans;
    private int nextLoanId;

    public LibraryManagementSystem() {
        this.books = new HashMap<>();
        this.members = new HashMap<>();
        this.loans = new HashMap<>();
        this.nextLoanId = 1;
    }

    // ========== Book Management ==========

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
        System.out.println("✓ Book added successfully: " + book.getTitle());
    }

    public void removeBook(String isbn) throws BookNotFoundException {
        if (!books.containsKey(isbn)) {
            throw new BookNotFoundException(isbn);
        }
        books.remove(isbn);
        System.out.println("✓ Book removed successfully");
    }

    public Book getBook(String isbn) throws BookNotFoundException {
        Book book = books.get(isbn);
        if (book == null) {
            throw new BookNotFoundException(isbn);
        }
        return book;
    }

    public List<Book> searchBooks(String query) {
        query = query.toLowerCase();
        final String searchQuery = query;
        
        return books.values().stream()
            .filter(book -> 
                book.getTitle().toLowerCase().contains(searchQuery) ||
                book.getAuthor().toLowerCase().contains(searchQuery) ||
                book.getGenre().toLowerCase().contains(searchQuery))
            .collect(Collectors.toList());
    }

    public List<Book> getAvailableBooks() {
        return books.values().stream()
            .filter(Book::isAvailable)
            .collect(Collectors.toList());
    }

    // ========== Member Management ==========

    public void addMember(Member member) {
        members.put(member.getMemberId(), member);
        System.out.println("✓ Member added successfully: " + member.getName());
    }

    public void removeMember(String memberId) throws MemberNotFoundException {
        if (!members.containsKey(memberId)) {
            throw new MemberNotFoundException(memberId);
        }
        members.remove(memberId);
        System.out.println("✓ Member removed successfully");
    }

    public Member getMember(String memberId) throws MemberNotFoundException {
        Member member = members.get(memberId);
        if (member == null) {
            throw new MemberNotFoundException(memberId);
        }
        return member;
    }

    // ========== Loan Management ==========

    public String borrowBook(String memberId, String isbn) 
            throws LibraryException {
        Member member = getMember(memberId);
        Book book = getBook(isbn);

        // Check if book is available
        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }

        // Check loan limit
        long activeLoanCount = getActiveLoansByMember(memberId).size();
        if (activeLoanCount >= member.getType().getMaxBooks()) {
            throw new LoanLimitExceededException(member.getType().getMaxBooks());
        }

        // Create loan
        String loanId = "L" + String.format("%05d", nextLoanId++);
        Loan loan = new Loan(loanId, memberId, isbn, member.getType().getLoanPeriodDays());
        loans.put(loanId, loan);

        // Update book availability
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        System.out.println("✓ Book borrowed successfully");
        System.out.println("  Loan ID: " + loanId);
        System.out.println("  Due Date: " + loan.getDueDate());
        
        return loanId;
    }

    public void returnBook(String loanId) throws LibraryException {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new LibraryException("Loan not found: " + loanId);
        }

        if (loan.getStatus() == Loan.LoanStatus.RETURNED) {
            throw new LibraryException("Book already returned");
        }

        // Update loan
        loan.setReturnDate(LocalDate.now());
        loan.setStatus(Loan.LoanStatus.RETURNED);

        // Update book availability
        Book book = getBook(loan.getIsbn());
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        System.out.println("✓ Book returned successfully");
        
        if (loan.getDaysOverdue() > 0) {
            double fine = calculateFine(loan.getDaysOverdue());
            System.out.println("  ⚠ Book was " + loan.getDaysOverdue() + " days overdue");
            System.out.println("  Fine: $" + String.format("%.2f", fine));
        }
    }

    private double calculateFine(long daysOverdue) {
        return daysOverdue * 0.50; // $0.50 per day
    }

    public List<Loan> getActiveLoansByMember(String memberId) {
        return loans.values().stream()
            .filter(loan -> loan.getMemberId().equals(memberId))
            .filter(loan -> loan.getStatus() == Loan.LoanStatus.ACTIVE)
            .collect(Collectors.toList());
    }

    public List<Loan> getOverdueLoans() {
        return loans.values().stream()
            .filter(Loan::isOverdue)
            .collect(Collectors.toList());
    }

    // ========== Reporting ==========

    public void printLibraryStatistics() {
        System.out.println("\n=== Library Statistics ===");
        System.out.println("Total Books: " + books.size());
        System.out.println("Total Members: " + members.size());
        System.out.println("Active Loans: " + loans.values().stream()
            .filter(l -> l.getStatus() == Loan.LoanStatus.ACTIVE).count());
        System.out.println("Overdue Loans: " + getOverdueLoans().size());
        System.out.println("Available Books: " + books.values().stream()
            .filter(Book::isAvailable).count());
    }

    public void printMemberLoans(String memberId) throws MemberNotFoundException {
        Member member = getMember(memberId);
        List<Loan> memberLoans = getActiveLoansByMember(memberId);
        
        System.out.println("\n=== Loans for " + member.getName() + " ===");
        if (memberLoans.isEmpty()) {
            System.out.println("No active loans");
        } else {
            for (Loan loan : memberLoans) {
                try {
                    Book book = getBook(loan.getIsbn());
                    System.out.println(loan);
                    System.out.println("  Book: " + book.getTitle());
                } catch (BookNotFoundException e) {
                    System.out.println("  Book details not found");
                }
            }
        }
    }
}