package com.bank.dao;

import com.bank.db.Database;
import com.bank.model.Account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    public boolean register(String username, String password, String fullName) {
        String sql = "INSERT INTO accounts(username, password, full_name, balance) VALUES(?,?,?,0)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public Account login(String username, String password) {
        String sql = "SELECT id, username, full_name, balance FROM accounts WHERE username=? AND password=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getDouble("balance"));
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }

    public Account findByUsername(String username) {
        String sql = "SELECT id, username, full_name, balance FROM accounts WHERE username=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getDouble("balance"));
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }

    public double getBalance(int id) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        }
        throw new SQLException("Account not found");
    }

    public boolean deposit(int id, double amount) {
        if (amount <= 0) return false;
        String sql = "UPDATE accounts SET balance = balance + ? WHERE id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean withdraw(int id, double amount) {
        if (amount <= 0) return false;
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                double bal;
                try (PreparedStatement ps = c.prepareStatement("SELECT balance FROM accounts WHERE id=?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        bal = rs.getDouble("balance");
                    }
                }
                if (bal < amount) { c.rollback(); return false; }
                try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance = balance - ? WHERE id=?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean transfer(int fromId, String toUsername, double amount) {
        if (amount <= 0) return false;
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int toId;
                try (PreparedStatement ps = c.prepareStatement("SELECT id FROM accounts WHERE username=?")) {
                    ps.setString(1, toUsername);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        toId = rs.getInt("id");
                    }
                }
                if (toId == fromId) { c.rollback(); return false; }

                double bal;
                try (PreparedStatement ps = c.prepareStatement("SELECT balance FROM accounts WHERE id=?")) {
                    ps.setInt(1, fromId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        bal = rs.getDouble("balance");
                    }
                }
                if (bal < amount) { c.rollback(); return false; }

                try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance = balance - ? WHERE id=?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, fromId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE id=?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, toId);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }
}
