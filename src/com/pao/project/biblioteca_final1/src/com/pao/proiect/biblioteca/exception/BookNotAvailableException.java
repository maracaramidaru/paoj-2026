package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.exception;

public class BookNotAvailableException extends Exception {
    public BookNotAvailableException(String title) {
        super("Cartea '" + title + "' nu este disponibila pentru imprumut.");
    }
}
