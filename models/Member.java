package models;

import java.time.LocalDate;

public class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private LocalDate membershipDate;
    private MembershipType type;

    public enum MembershipType {
        STANDARD(3, 14),
        PREMIUM(5, 21),
        STUDENT(2, 14);

        private final int maxBooks;
        private final int loanPeriodDays;

        MembershipType(int maxBooks, int loanPeriodDays) {
            this.maxBooks = maxBooks;
            this.loanPeriodDays = loanPeriodDays;
        }

        public int getMaxBooks() { return maxBooks; }
        public int getLoanPeriodDays() { return loanPeriodDays; }
    }

    public Member(String memberId, String name, String email, String phone, MembershipType type) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = LocalDate.now();
        this.type = type;
    }

    // Getters
    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getMembershipDate() { return membershipDate; }
    public MembershipType getType() { return type; }

    @Override
    public String toString() {
        return String.format("ID: %s | %s (%s) | %s | Member since: %s",
            memberId, name, type, email, membershipDate);
    }
}