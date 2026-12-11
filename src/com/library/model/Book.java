package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(String id, String title, int year, String author, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
        this.borrowed = false;
        this.borrowerName = "";
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String borrowerName) {
        if (borrowed) {
            throw new IllegalStateException("This book is already borrowed by " + this.borrowerName + ".");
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
            throw new IllegalStateException("This book is already available.");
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
        return "Book Details:\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Author: " + author + "\n"
                + "Year: " + getYear() + "\n"
                + "Genre: " + genre + "\n"
                + "Status: " + status;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + author + " (" + genre + ")";
    }
}