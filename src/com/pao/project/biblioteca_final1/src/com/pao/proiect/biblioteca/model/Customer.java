package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.model;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {

    private static final int MAX_BOOKS_ALLOWED = 5;
    private List<Loan> loanHistory;

    public Customer(int id, String fullName) {
        super(id, fullName);
        this.loanHistory = new ArrayList<>();
    }

    @Override
    public String getRol() {
        return "Cititor";
    }

    public int getMaxBooksAllowed() {
        return MAX_BOOKS_ALLOWED;
    }

    public List<Loan> getLoanHistory() {
        return new ArrayList<>(loanHistory);
    }

    public void addLoan(Loan loan) {
        loanHistory.add(loan);
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", nume=" + fullName + ", maxCarti=" + MAX_BOOKS_ALLOWED + "}";
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
