import java.util.*;
import exceptions.LibraryException;
import models.Book;
import models.Member;

// ============= Main Application =============

public class LibraryManagementDemo {
    public static void main(String[] args) {
        LibraryManagementSystem library = new LibraryManagementSystem();

        System.out.println("=== Library Management System Demo ===\n");

        try {
            // Add books
            System.out.println("--- Adding Books ---");
            library.addBook(new Book("978-0-13-468599-1", 
                "Effective Java", "Joshua Bloch", "Programming", 2018, 3));
            library.addBook(new Book("978-0-13-597880-0", 
                "Clean Code", "Robert C. Martin", "Programming", 2008, 2));
            library.addBook(new Book("978-0-13-468234-1", 
                "Design Patterns", "Gang of Four", "Software Engineering", 1994, 2));
            library.addBook(new Book("978-1-11-875766-9", 
                "Introduction to Algorithms", "Cormen et al.", "Computer Science", 2009, 1));

            // Add members
            System.out.println("\n--- Adding Members ---");
            library.addMember(new Member("M001", "Alice Johnson", 
                "alice@email.com", "555-0101", Member.MembershipType.PREMIUM));
            library.addMember(new Member("M002", "Bob Smith", 
                "bob@email.com", "555-0102", Member.MembershipType.STANDARD));
            library.addMember(new Member("M003", "Charlie Brown", 
                "charlie@email.com", "555-0103", Member.MembershipType.STUDENT));

            // Search books
            System.out.println("\n--- Searching for 'java' ---");
            List<Book> searchResults = library.searchBooks("java");
            searchResults.forEach(System.out::println);

            // Borrow books
            System.out.println("\n--- Borrowing Books ---");
            library.borrowBook("M001", "978-0-13-468599-1");
            library.borrowBook("M001", "978-0-13-597880-0");
            library.borrowBook("M002", "978-1-11-875766-9");

            // Display member loans
            library.printMemberLoans("M001");
            library.printMemberLoans("M002");
            library.printMemberLoans("M003");

            // Try to borrow unavailable book
            System.out.println("\n--- Attempting to borrow unavailable book ---");
            try {
                library.borrowBook("M002", "978-1-11-875766-9");
            } catch (LibraryException e) {
                System.out.println("caught exception: " + e.getMessage());
            }

            // Return a book
            System.out.println("\n--- Returning a Book ---");
            library.returnBook("L00001");

            // Display statistics
            library.printLibraryStatistics();

            // Display available books
            System.out.println("\n--- Available Books ---");
            library.getAvailableBooks().forEach(System.out::println);

        } catch (LibraryException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}