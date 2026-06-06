package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.service;

import com.pao.proiect.biblioteca.model.Book;
import com.pao.proiect.biblioteca.model.Review;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReviewService {

    private static ReviewService instance;
    private final List<Review> reviews;

    private ReviewService() {
        this.reviews = new ArrayList<>();
    }

    public static ReviewService getInstance() {
        if (instance == null) {
            instance = new ReviewService();
        }
        return instance;
    }

    public void addReview(Review review) {
        if (review == null) throw new IllegalArgumentException("Recenzia nu poate fi null.");
        reviews.add(review);
        AuditService.getInstance().log("adauga_recenzie");
        System.out.println("Recenzie adaugata pentru '" + review.getBook().getTitle() + "'");
    }

    public void removeReview(Review review) {
        reviews.remove(review);
        AuditService.getInstance().log("sterge_recenzie");
    }

    public List<Review> getReviewsForBook(Book book) {
        AuditService.getInstance().log("cauta_recenzii_carte");
        return reviews.stream()
                .filter(r -> r.getBook().equals(book))
                .collect(Collectors.toList());
    }

    public void listAll() {
        AuditService.getInstance().log("listeaza_recenzii");
        if (reviews.isEmpty()) {
            System.out.println("  (nicio recenzie)");
            return;
        }
        for (Review r : reviews) {
            System.out.println("  " + r);
        }
    }
}
