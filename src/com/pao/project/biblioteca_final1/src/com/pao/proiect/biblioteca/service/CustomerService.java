package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.service;

import com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.exception.CustomerNotFoundException;
import com.pao.proiect.biblioteca.model.Customer;
import com.pao.proiect.biblioteca.model.Loan;

import java.util.*;

public class CustomerService {

    private static CustomerService instance;
    private final Map<Integer, Customer> customersById;

    private CustomerService() {
        this.customersById = new LinkedHashMap<>();
    }

    public static CustomerService getInstance() {
        if (instance == null) {
            instance = new CustomerService();
        }
        return instance;
    }

    public void registerCustomer(Customer customer) {
        if (customer == null) throw new IllegalArgumentException("Cititorul nu poate fi null.");
        if (customersById.containsKey(customer.getId())) {
            System.out.println("Cititorul cu ID " + customer.getId() + " exista deja.");
            return;
        }
        customersById.put(customer.getId(), customer);
        AuditService.getInstance().log("inregistreaza_cititor");
        System.out.println("Cititor inregistrat: " + customer.getFullName());
    }

    public void removeCustomer(int customerId) throws CustomerNotFoundException {
        Customer c = customersById.remove(customerId);
        if (c == null) throw new CustomerNotFoundException(customerId);
        AuditService.getInstance().log("sterge_cititor");
        System.out.println("Cititor eliminat: " + c.getFullName());
    }

    public Customer findById(int customerId) throws CustomerNotFoundException {
        Customer c = customersById.get(customerId);
        if (c == null) throw new CustomerNotFoundException(customerId);
        AuditService.getInstance().log("cauta_cititor");
        return c;
    }

    public Customer findByName(String name) throws CustomerNotFoundException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Numele nu poate fi gol.");
        return customersById.values().stream()
                .filter(c -> c.getFullName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new CustomerNotFoundException(name));
    }

    public void listAll() {
        AuditService.getInstance().log("listeaza_cititori");
        if (customersById.isEmpty()) {
            System.out.println("  (niciun cititor inregistrat)");
            return;
        }
        for (Customer c : customersById.values()) {
            System.out.println("  " + c);
        }
    }

    public void showLoanHistory(int customerId) throws CustomerNotFoundException {
        Customer c = findById(customerId);
        List<Loan> history = c.getLoanHistory();
        if (history.isEmpty()) {
            System.out.println("  " + c.getFullName() + " nu are niciun imprumut in istoric.");
        } else {
            System.out.println("  Istoricul imprumuturilor pentru " + c.getFullName() + ":");
            for (Loan loan : history) {
                System.out.println("    - " + loan);
            }
        }
    }
}
