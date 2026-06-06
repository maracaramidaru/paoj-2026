package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {
    private Book book;
    private Customer customer;
    private LocalDate borrowDate;
    private LocalDate returnDate;

    public Loan(Book book, Customer customer) {
        this.book = book;
        this.customer = customer;
        this.borrowDate = LocalDate.now();
        this.returnDate = null;
    }

    public Book getBook() { return book; }
    public Customer getCustomer() { return customer; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }

    public void markReturned() {
        this.returnDate = LocalDate.now();
    }

    @Override
    public String toString() {
        String status = isReturned() ? "returnat la " + returnDate : "activ";
        return customer.getFullName() + " a imprumutat '" + book.getTitle() + "' la " + borrowDate + " [" + status + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan)) return false;
        Loan loan = (Loan) o;
        return Objects.equals(book, loan.book) && Objects.equals(customer, loan.customer) && Objects.equals(borrowDate, loan.borrowDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(book, customer, borrowDate);
    }
}
