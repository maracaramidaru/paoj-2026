package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.Book;
import com.pao.proiect.biblioteca.model.Customer;
import com.pao.proiect.biblioteca.model.Loan;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanRepository implements Repository<Loan, Integer> {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Loan loan) {
        String sql = "INSERT INTO loans (book_id, customer_id, borrow_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, loan.getBook().getBookId());
            ps.setInt(2, loan.getCustomer().getId());
            ps.setDate(3, Date.valueOf(loan.getBorrowDate()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Loan: " + e.getMessage(), e);
        }
    }

    public void saveLoanAndMarkBookUnavailable(Loan loan) throws SQLException {
        Connection c = conn();
        c.setAutoCommit(false);
        try {

            String sqlLoan = "INSERT INTO loans (book_id, customer_id, borrow_date) VALUES (?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sqlLoan)) {
                ps.setInt(1, loan.getBook().getBookId());
                ps.setInt(2, loan.getCustomer().getId());
                ps.setDate(3, Date.valueOf(loan.getBorrowDate()));
                ps.executeUpdate();
            }

            String sqlBook = "UPDATE books SET available = 0, borrow_count = borrow_count + 1 WHERE book_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sqlBook)) {
                ps.setInt(1, loan.getBook().getBookId());
                ps.executeUpdate();
            }

            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }

    public void returnLoanAndMarkBookAvailable(int loanId, int bookId) throws SQLException {
        Connection c = conn();
        c.setAutoCommit(false);
        try {
            String sqlLoan = "UPDATE loans SET return_date = ? WHERE loan_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sqlLoan)) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, loanId);
                ps.executeUpdate();
            }

            String sqlBook = "UPDATE books SET available = 1 WHERE book_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sqlBook)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        String sql = "SELECT l.*, b.title, b.author, b.publication_year, b.isbn_code, b.available, b.borrow_count, " +
                     "c.name AS cat_name, cu.full_name " +
                     "FROM loans l " +
                     "JOIN books b ON l.book_id = b.book_id " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "JOIN customers cu ON l.customer_id = cu.customer_id " +
                     "WHERE l.loan_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Loan: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll() {
        String sql = "SELECT l.*, b.title, b.author, b.publication_year, b.isbn_code, b.available, b.borrow_count, " +
                     "c.name AS cat_name, cu.full_name " +
                     "FROM loans l " +
                     "JOIN books b ON l.book_id = b.book_id " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "JOIN customers cu ON l.customer_id = cu.customer_id " +
                     "ORDER BY l.borrow_date DESC";
        List<Loan> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Loan: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Loan loan) {

    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM loans WHERE loan_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Loan: " + e.getMessage(), e);
        }
    }
    public void deleteAll() {
        String sql = "DELETE FROM loans";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare deleteAll Loan: " + e.getMessage(), e);
        }
    }
    public List<String> getActiveLoansWithDetails() {
        String sql = "SELECT cu.full_name, b.title, b.author, l.borrow_date " +
                     "FROM loans l " +
                     "JOIN books b ON l.book_id = b.book_id " +
                     "JOIN customers cu ON l.customer_id = cu.customer_id " +
                     "WHERE l.return_date IS NULL " +
                     "ORDER BY l.borrow_date";
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("full_name") + " | '" + rs.getString("title") +
                           "' de " + rs.getString("author") +
                           " | imprumutat la: " + rs.getDate("borrow_date"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN imprumuturi active: " + e.getMessage(), e);
        }
        return result;
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        com.pao.proiect.biblioteca.model.ISBN isbn =
                new com.pao.proiect.biblioteca.model.ISBN(rs.getString("isbn_code"));
        String catName = rs.getString("cat_name");
        com.pao.proiect.biblioteca.model.Category cat =
                (catName != null) ? new com.pao.proiect.biblioteca.model.Category(catName) : null;

        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getInt("publication_year"),
                isbn, cat);
        book.setAvailable(rs.getBoolean("available"));

        Customer customer = new Customer(rs.getInt("customer_id"), rs.getString("full_name"));
        Loan loan = new Loan(book, customer);

        Date rd = rs.getDate("return_date");
        if (rd != null) loan.markReturned();
        return loan;
    }
}
