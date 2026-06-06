package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

import java.time.LocalDate;

public class Review {
    private Book book;
    private Customer customer;
    private String comment;
    private int rating; 
    private LocalDate date;

    public Review(Book book, Customer customer, String comment, int rating) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating-ul trebuie sa fie intre 1 si 5.");
        this.book = book;
        this.customer = customer;
        this.comment = comment;
        this.rating = rating;
        this.date = LocalDate.now();
    }

    public Book getBook() { return book; }
    public Customer getCustomer() { return customer; }
    public String getComment() { return comment; }
    public int getRating() { return rating; }
    public LocalDate getDate() { return date; }

    @Override
    public String toString() {
        return customer.getFullName() + " a dat '" + book.getTitle() + "' nota " + rating + "/5: \"" + comment + "\" (" + date + ")";
    }
}
