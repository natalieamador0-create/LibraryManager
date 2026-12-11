package com.library.model;

import java.time.Year;

public abstract class LibraryItem {
    private final String id;
    private String title;
    private int year;

    public LibraryItem(String id, String title, int year) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        this.id = id.trim();
        setTitle(title);
        setYear(year);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < 1450 || year > currentYear) {
            throw new IllegalArgumentException("Year must be between 1450 and " + currentYear + ".");
        }
        this.year = year;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return String.format("[%s] %s (%d)", id, title, year);
    }
}