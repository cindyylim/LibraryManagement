package exceptions;

public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("Book not available: " + title);
    }
}