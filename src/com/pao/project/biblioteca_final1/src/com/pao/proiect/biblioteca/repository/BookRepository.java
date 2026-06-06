package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.Book;
import com.pao.proiect.biblioteca.model.Category;
import com.pao.proiect.biblioteca.model.ISBN;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookRepository implements Repository<Book, Integer> {

    private final CategoryRepository categoryRepo = new CategoryRepository();

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Book book) {
        String sql = "INSERT IGNORE INTO books (book_id, title, author, publication_year, isbn_code, category_id, available, borrow_count) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, book.getBookId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getPublicationYear());
            ps.setString(5, book.getIsbn().getCode());
            if (book.getCategory() != null) {
                int catId = categoryRepo.getIdByName(book.getCategory().getName());
                if (catId == -1) {
                    categoryRepo.save(book.getCategory());
                    catId = categoryRepo.getIdByName(book.getCategory().getName());
                }
                ps.setInt(6, catId);
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setBoolean(7, book.isAvailable());
            ps.setInt(8, book.getBorrowCount());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Book: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        String sql = "SELECT b.*, c.name AS cat_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "WHERE b.book_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Book: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT b.*, c.name AS cat_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "ORDER BY b.title";
        List<Book> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Book: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Book book) {
        String sql = "UPDATE books SET title=?, author=?, publication_year=?, isbn_code=?, available=?, borrow_count=? WHERE book_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getIsbn().getCode());
            ps.setBoolean(5, book.isAvailable());
            ps.setInt(6, book.getBorrowCount());
            ps.setInt(7, book.getBookId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare update Book: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM books WHERE book_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Book: " + e.getMessage(), e);
        }
    }

    public List<String> getTopBorrowedBooksWithCategory() {
        String sql = "SELECT b.title, b.author, b.borrow_count, COALESCE(c.name,'N/A') AS cat_name " +
                     "FROM books b LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "ORDER BY b.borrow_count DESC LIMIT 5";
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("title") + " de " + rs.getString("author") +
                           " | imprumuturi: " + rs.getInt("borrow_count") +
                           " | categorie: " + rs.getString("cat_name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN top carti: " + e.getMessage(), e);
        }
        return result;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        int id            = rs.getInt("book_id");
        String title      = rs.getString("title");
        String author     = rs.getString("author");
        int year          = rs.getInt("publication_year");
        ISBN isbn         = new ISBN(rs.getString("isbn_code"));
        String catName    = rs.getString("cat_name");
        Category category = (catName != null) ? new Category(catName) : null;

        Book book = new Book(id, title, author, year, isbn, category);
        book.setAvailable(rs.getBoolean("available"));
        int bc = rs.getInt("borrow_count");
        for (int i = 0; i < bc; i++) book.incrementBorrowCount();
        return book;
    }
}
