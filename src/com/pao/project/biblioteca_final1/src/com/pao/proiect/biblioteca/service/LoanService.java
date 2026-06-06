package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.service;

import com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.exception.BookNotAvailableException;
import com.pao.proiect.biblioteca.model.Book;
import com.pao.proiect.biblioteca.model.Customer;
import com.pao.proiect.biblioteca.model.Loan;
import com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository.LoanRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoanService {

    private static LoanService instance;

    private final List<Loan> activeLoans;
    private final LoanRepository loanRepository;

    private LoanService() {
        this.activeLoans    = new ArrayList<>();
        this.loanRepository = new LoanRepository();
    }

    public static LoanService getInstance() {
        if (instance == null) {
            instance = new LoanService();
        }
        return instance;
    }

    public void borrowBook(Book book, Customer customer) throws BookNotAvailableException {
        if (book == null || customer == null) throw new IllegalArgumentException("Parametrii nu pot fi null.");

        BookService.getInstance().borrowBook(book);

        Loan loan = new Loan(book, customer);
        activeLoans.add(loan);
        customer.addLoan(loan);

        try {
            loanRepository.saveLoanAndMarkBookUnavailable(loan);
        } catch (SQLException e) {

            book.setAvailable(true);
            activeLoans.remove(loan);
            throw new RuntimeException("Eroare DB la imprumut: " + e.getMessage(), e);
        }

        AuditService.getInstance().log("imprumuta_carte");
        System.out.println("Imprumut inregistrat: " + loan);
    }

    public void returnBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Cartea nu poate fi null.");

        Loan loanToClose = activeLoans.stream()
                .filter(l -> l.getBook().equals(book) && !l.isReturned())
                .findFirst().orElse(null);

        if (loanToClose != null) {
            loanToClose.markReturned();
            activeLoans.remove(loanToClose);
            BookService.getInstance().returnBook(book);
            AuditService.getInstance().log("returneaza_carte");
            System.out.println("Carte returnata: " + book.getTitle());
        } else {
            System.out.println("Nu exista un imprumut activ pentru cartea: " + book.getTitle());
        }
    }

    public void showActiveLoans() {
        AuditService.getInstance().log("listeaza_imprumuturi_active");
        if (activeLoans.isEmpty()) {
            System.out.println("  (niciun imprumut activ)");
            return;
        }
        for (Loan l : activeLoans) {
            System.out.println("  " + l);
        }
    }
}
