package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.exception;

public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(int id) {
        super("Cititorul cu ID-ul " + id + " nu a fost gasit in sistem.");
    }

    public CustomerNotFoundException(String name) {
        super("Cititorul '" + name + "' nu a fost gasit in sistem.");
    }
}
