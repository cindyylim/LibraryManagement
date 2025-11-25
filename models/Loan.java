package models;

import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

public class Loan {
    private String loanId;
    private String memberId;
    private String isbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public enum LoanStatus {
        ACTIVE, RETURNED, OVERDUE
    }

    public Loan(String loanId, String memberId, String isbn, int loanPeriodDays) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(loanPeriodDays);
        this.status = LoanStatus.ACTIVE;
    }

    // Getters and setters
    public String getLoanId() { return loanId; }
    public String getMemberId() { return memberId; }
    public String getIsbn() { return isbn; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }

    public void setReturnDate(LocalDate date) { this.returnDate = date; }
    public void setStatus(LoanStatus status) { this.status = status; }

    public boolean isOverdue() {
        return status == LoanStatus.ACTIVE && LocalDate.now().isAfter(dueDate);
    }

    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    @Override
    public String toString() {
        String statusStr = isOverdue() ? "OVERDUE (" + getDaysOverdue() + " days)" : status.toString();
        return String.format("Loan ID: %s | Member: %s | ISBN: %s | Borrowed: %s | Due: %s | Status: %s",
            loanId, memberId, isbn, borrowDate, dueDate, statusStr);
    }
}