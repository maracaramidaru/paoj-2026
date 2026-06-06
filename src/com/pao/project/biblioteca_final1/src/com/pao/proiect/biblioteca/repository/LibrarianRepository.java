package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.Librarian;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LibrarianRepository implements Repository<Librarian, Integer> {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Librarian librarian) {
        String sql = "INSERT IGNORE INTO librarians (librarian_id, full_name, department) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, librarian.getId());
            ps.setString(2, librarian.getFullName());
            ps.setString(3, librarian.getDepartment());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Librarian: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Librarian> findById(Integer id) {
        String sql = "SELECT * FROM librarians WHERE librarian_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Librarian(
                            rs.getInt("librarian_id"),
                            rs.getString("full_name"),
                            rs.getString("department")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Librarian: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Librarian> findAll() {
        String sql = "SELECT * FROM librarians ORDER BY full_name";
        List<Librarian> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Librarian(
                        rs.getInt("librarian_id"),
                        rs.getString("full_name"),
                        rs.getString("department")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Librarian: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Librarian librarian) {
        String sql = "UPDATE librarians SET full_name = ?, department = ? WHERE librarian_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, librarian.getFullName());
            ps.setString(2, librarian.getDepartment());
            ps.setInt(3, librarian.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare update Librarian: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM librarians WHERE librarian_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Librarian: " + e.getMessage(), e);
        }
    }
}
