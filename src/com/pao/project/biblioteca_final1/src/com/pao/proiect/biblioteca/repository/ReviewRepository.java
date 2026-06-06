package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.*;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewRepository implements Repository<Review, Integer> {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Review review) {
        String sql = "INSERT INTO reviews (book_id, customer_id, comment, rating, review_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, review.getBook().getBookId());
            ps.setInt(2, review.getCustomer().getId());
            ps.setString(3, review.getComment());
            ps.setInt(4, review.getRating());
            ps.setDate(5, Date.valueOf(review.getDate()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Review: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Review> findById(Integer id) {
        String sql = "SELECT r.*, b.title, b.author, b.publication_year, b.isbn_code, b.available, b.borrow_count, " +
                     "c.name AS cat_name, cu.full_name " +
                     "FROM reviews r " +
                     "JOIN books b ON r.book_id = b.book_id " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "JOIN customers cu ON r.customer_id = cu.customer_id " +
                     "WHERE r.review_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Review: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Review> findAll() {
        String sql = "SELECT r.*, b.title, b.author, b.publication_year, b.isbn_code, b.available, b.borrow_count, " +
                     "c.name AS cat_name, cu.full_name " +
                     "FROM reviews r " +
                     "JOIN books b ON r.book_id = b.book_id " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "JOIN customers cu ON r.customer_id = cu.customer_id " +
                     "ORDER BY r.review_date DESC";
        List<Review> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Review: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Review review) {

    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM reviews WHERE review_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Review: " + e.getMessage(), e);
        }
    }
    public void deleteAll() {
        String sql = "DELETE FROM reviews";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare deleteAll Review: " + e.getMessage(), e);
        }
    }
    private Review mapRow(ResultSet rs) throws SQLException {
        String catName = rs.getString("cat_name");
        Category cat = (catName != null) ? new Category(catName) : null;
        ISBN isbn = new ISBN(rs.getString("isbn_code"));

        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("publication_year"),
                isbn, cat);
        book.setAvailable(rs.getBoolean("available"));

        Customer customer = new Customer(rs.getInt("customer_id"), rs.getString("full_name"));

        return new Review(book, customer, rs.getString("comment"), rs.getInt("rating"));
    }
}
