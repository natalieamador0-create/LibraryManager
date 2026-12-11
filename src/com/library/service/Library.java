package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import java.util.ArrayList;
import java.util.List;

public class Library {
    private final List<LibraryItem> items;
    private int nextIdNumber;

    public Library() {
        this.items = new ArrayList<>();
        this.nextIdNumber = 1;
    }

    public String generateNextId() {
        String id = String.format("LIB-%03d", nextIdNumber);
        nextIdNumber++;
        return id;
    }

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }

    public List<LibraryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public LibraryItem findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String targetId = id.trim();
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(targetId)) {
                return item;
            }
        }
        return null;
    }

    public boolean removeItemById(String id) {
        LibraryItem target = findById(id);
        if (target == null) {
            return false;
        }
        return items.remove(target);
    }

    public void updateBook(String id, String title, String author, int year, String genre) {
        LibraryItem item = findById(id);
        if (!(item instanceof Book)) {
            throw new IllegalArgumentException("Book not found for ID: " + id);
        }
        Book book = (Book) item;
        book.setTitle(title);
        book.setAuthor(author);
        book.setYear(year);
        book.setGenre(genre);
    }

    public void updateMagazine(String id, String title, int year, int issueNumber) {
        LibraryItem item = findById(id);
        if (!(item instanceof Magazine)) {
            throw new IllegalArgumentException("Magazine not found for ID: " + id);
        }
        Magazine magazine = (Magazine) item;
        magazine.setTitle(title);
        magazine.setYear(year);
        magazine.setIssueNumber(issueNumber);
    }

    public List<LibraryItem> search(String keyword) {
        List<LibraryItem> matches = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            matches.addAll(items);
            return matches;
        }
        String lower = keyword.trim().toLowerCase();
        for (LibraryItem item : items) {
            boolean idMatch = item.getId().toLowerCase().contains(lower);
            boolean titleMatch = item.getTitle().toLowerCase().contains(lower);
            boolean authorMatch = false;
            if (item instanceof Book) {
                authorMatch = ((Book) item).getAuthor().toLowerCase().contains(lower);
            }
            if (idMatch || titleMatch || authorMatch) {
                matches.add(item);
            }
        }
        return matches;
    }
}