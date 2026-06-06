package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.repository;

import com.pao.proiect.biblioteca.model.Customer;
import com.pao.proiect.biblioteca.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository implements Repository<Customer, Integer> {

    private Connection conn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void save(Customer customer) {
        String sql = "INSERT IGNORE INTO customers (customer_id, full_name) VALUES (?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, customer.getId());
            ps.setString(2, customer.getFullName());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare save Customer: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Customer> findById(Integer id) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Customer(rs.getInt("customer_id"), rs.getString("full_name")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findById Customer: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers ORDER BY full_name";
        List<Customer> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Customer(rs.getInt("customer_id"), rs.getString("full_name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare findAll Customer: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Customer customer) {
        String sql = "UPDATE customers SET full_name = ? WHERE customer_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setInt(2, customer.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare update Customer: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare delete Customer: " + e.getMessage(), e);
        }
    }

    public List<String> getCustomersWithActiveLoanCount() {
        String sql = "SELECT c.full_name, COUNT(l.loan_id) AS active_loans " +
                     "FROM customers c " +
                     "LEFT JOIN loans l ON c.customer_id = l.customer_id AND l.return_date IS NULL " +
                     "GROUP BY c.customer_id, c.full_name " +
                     "ORDER BY active_loans DESC";
        List<String> result = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("full_name") + " – imprumuturi active: " + rs.getInt("active_loans"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare JOIN cititori+imprumuturi: " + e.getMessage(), e);
        }
        return result;
    }
}
