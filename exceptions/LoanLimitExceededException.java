package exceptions;

public class LoanLimitExceededException extends LibraryException {
    public LoanLimitExceededException(int limit) {
        super("Member has reached maximum loan limit: " + limit);
    }
}
