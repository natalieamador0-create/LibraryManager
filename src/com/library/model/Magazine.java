package com.library.model;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;
    private boolean borrowed;
    private String borrowerName;

    public Magazine(String id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
        this.borrowed = false;
        this.borrowerName = "";
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than zero.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String borrowerName) {
        if (borrowed) {
            throw new IllegalStateException("This magazine is already borrowed by " + this.borrowerName + ".");
        }
        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.borrowerName = borrowerName.trim();
        this.borrowed = true;
    }

    @Override
    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("This magazine is already available.");
        }
        this.borrowerName = "";
        this.borrowed = false;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getDetails() {
        String status = borrowed ? "Borrowed by " + borrowerName : "Available";
        return "Magazine Details:\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Issue Number: " + issueNumber + "\n"
                + "Year: " + getYear() + "\n"
                + "Status: " + status;
    }

    @Override
    public String toString() {
        return super.toString() + " - Issue #" + issueNumber;
    }
}