package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

import java.util.Objects;

public class Book implements Comparable<Book> {
    private int bookId;
    private String title;
    private String author;
    private int publicationYear;
    private ISBN isbn;
    private Category category;
    private boolean available;
    private int borrowCount;

    public Book(int bookId, String title, String author, int publicationYear, ISBN isbn, Category category) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Titlul nu poate fi gol.");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("Autorul nu poate fi gol.");
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.isbn = isbn;
        this.category = category;
        this.available = true;
        this.borrowCount = 0;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public ISBN getIsbn() { return isbn; }
    public Category getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public int getBorrowCount() { return borrowCount; }

    public void setAvailable(boolean available) { this.available = available; }
    public void incrementBorrowCount() { this.borrowCount++; }

    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    @Override
    public String toString() {
        return "Book{id=" + bookId + ", titlu='" + title + "', autor='" + author
                + "', an=" + publicationYear + ", disponibil=" + available + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return bookId == book.bookId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookId);
    }
}
