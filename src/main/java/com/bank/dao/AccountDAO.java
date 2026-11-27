package com.bank.dao;

import com.bank.db.Database;
import com.bank.model.Account;
import com.bank.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean register(String username, String password, String fullName) {
        String sql = "INSERT INTO accounts(username, password, full_name, balance) VALUES(?,?,?,0.00)";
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
                if (rs.next()) return readAccount(rs);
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
                if (rs.next()) return readAccount(rs);
            }
        } catch (SQLException ignored) {}
        return null;
    }

    public double getBalance(int id) throws SQLException {
        try (Connection c = Database.getConnection()) {
            return readBalance(c, id);
        }
    }

    public boolean deposit(int id, double amount) {
        if (amount <= 0) return false;
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                updateBalance(c, id, amount);
                double bal = readBalance(c, id);
                recordTx(c, id, null, "DEPOSIT", amount, bal);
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

    public boolean withdraw(int id, double amount) {
        if (amount <= 0) return false;
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                double bal = readBalance(c, id);
                if (bal < amount) { c.rollback(); return false; }
                updateBalance(c, id, -amount);
                double newBal = bal - amount;
                recordTx(c, id, null, "WITHDRAW", amount, newBal);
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
                Integer toId = findIdByUsername(c, toUsername);
                if (toId == null || toId == fromId) { c.rollback(); return false; }

                double fromBal = readBalance(c, fromId);
                if (fromBal < amount) { c.rollback(); return false; }

                updateBalance(c, fromId, -amount);
                updateBalance(c, toId, amount);

                double fromAfter = fromBal - amount;
                double toAfter = readBalance(c, toId);
                recordTx(c, fromId, toId, "TRANSFER_OUT", amount, fromAfter);
                recordTx(c, toId, fromId, "TRANSFER_IN", amount, toAfter);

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

    public List<Transaction> getStatement(int accountId) {
        String sql = """
            SELECT t.id, t.type, t.amount, t.balance_after, t.created_at, a.username AS cp_username
            FROM transactions t
            LEFT JOIN accounts a ON a.id = t.counterparty_id
            WHERE t.account_id = ?
            ORDER BY t.created_at DESC, t.id DESC
            """;
        List<Transaction> out = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Transaction(
                            rs.getInt("id"),
                            rs.getString("type"),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after"),
                            rs.getString("cp_username"),
                            rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException ignored) {}
        return out;
    }

    private Account readAccount(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("full_name"),
                rs.getDouble("balance"));
    }

    private double readBalance(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT balance FROM accounts WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Account not found");
                return rs.getDouble("balance");
            }
        }
    }

    private void updateBalance(Connection c, int id, double delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE id=?")) {
            ps.setDouble(1, delta);
            ps.setInt(2, id);
            if (ps.executeUpdate() != 1) throw new SQLException("Update failed for account " + id);
        }
    }

    private Integer findIdByUsername(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM accounts WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        }
    }

    private void recordTx(Connection c, int accountId, Integer counterpartyId,
                          String type, double amount, double balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions(account_id, counterparty_id, type, amount, balance_after) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            if (counterpartyId == null) ps.setNull(2, java.sql.Types.INTEGER);
            else ps.setInt(2, counterpartyId);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setDouble(5, balanceAfter);
            ps.executeUpdate();
        }
    }
}
