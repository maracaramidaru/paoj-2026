package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.Category;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryRepository implements Repository<Category, Integer> {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Category category) {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Category: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT * FROM categories WHERE category_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Category(rs.getString("name")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Category: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Category> findByName(String name) {
        String sql = "SELECT * FROM categories WHERE name = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Category(rs.getString("name")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findByName Category: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public int getIdByName(String name) {
        String sql = "SELECT category_id FROM categories WHERE name = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("category_id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare getIdByName Category: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT * FROM categories ORDER BY name";
        List<Category> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Category: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Category category) {

    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM categories WHERE category_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Category: " + e.getMessage(), e);
        }
    }
}
