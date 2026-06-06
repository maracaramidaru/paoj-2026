package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.service;

import com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.exception.BookNotAvailableException;
import com.pao.proiect.biblioteca.model.Book;

import java.util.*;

public class BookService {

    private static BookService instance;

    private final TreeSet<Book> catalog;
    private final Map<String, List<Book>> booksByAuthor;
    private final Map<String, List<Book>> booksByCategory;

    private BookService() {
        this.catalog = new TreeSet<>();
        this.booksByAuthor = new HashMap<>();
        this.booksByCategory = new HashMap<>();
    }

    public static BookService getInstance() {
        if (instance == null) {
            instance = new BookService();
        }
        return instance;
    }

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Cartea nu poate fi null.");
        catalog.add(book);
        booksByAuthor.computeIfAbsent(book.getAuthor(), k -> new ArrayList<>()).add(book);
        if (book.getCategory() != null) {
            booksByCategory.computeIfAbsent(book.getCategory().getName(), k -> new ArrayList<>()).add(book);
        }
        AuditService.getInstance().log("adauga_carte");
        System.out.println("Carte adaugata: " + book.getTitle());
    }

    public void removeBook(int bookId) {
        Book toRemove = findById(bookId);
        if (toRemove != null) {
            catalog.remove(toRemove);
            List<Book> authorBooks = booksByAuthor.get(toRemove.getAuthor());
            if (authorBooks != null) authorBooks.remove(toRemove);
            AuditService.getInstance().log("sterge_carte");
            System.out.println("Carte eliminata: " + toRemove.getTitle());
        } else {
            System.out.println("Cartea cu ID " + bookId + " nu a fost gasita.");
        }
    }

    public Book findById(int bookId) {
        AuditService.getInstance().log("cauta_carte_id");
        return catalog.stream().filter(b -> b.getBookId() == bookId).findFirst().orElse(null);
    }

    public List<Book> searchByTitle(String title) {
        if (title == null || title.isBlank()) return Collections.emptyList();
        AuditService.getInstance().log("cauta_carte_titlu");
        List<Book> results = new ArrayList<>();
        for (Book b : catalog) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(b);
            }
        }
        return results;
    }

    public List<Book> searchByAuthor(String author) {
        if (author == null || author.isBlank()) return Collections.emptyList();
        return booksByAuthor.getOrDefault(author, Collections.emptyList());
    }

    public List<Book> getBooksByCategory(String categoryName) {
        return booksByCategory.getOrDefault(categoryName, Collections.emptyList());
    }

    public void borrowBook(Book book) throws BookNotAvailableException {
        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }
        book.setAvailable(false);
        book.incrementBorrowCount();
    }

    public void returnBook(Book book) {
        book.setAvailable(true);
    }

    public List<Book> getTopBorrowedBooks(int n) {
        List<Book> sorted = new ArrayList<>(catalog);
        sorted.sort(Comparator.comparingInt(Book::getBorrowCount).reversed());
        return sorted.subList(0, Math.min(n, sorted.size()));
    }

    public void listAll() {
        AuditService.getInstance().log("listeaza_carti");
        if (catalog.isEmpty()) {
            System.out.println("  (catalog gol)");
            return;
        }
        for (Book b : catalog) {
            System.out.println("  " + b);
        }
    }
}
