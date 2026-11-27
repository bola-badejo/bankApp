package com.bank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:bank.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not on classpath", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static void init() {
        String accounts = """
            CREATE TABLE IF NOT EXISTS accounts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                full_name TEXT NOT NULL,
                balance NUMERIC(10, 2) NOT NULL DEFAULT 0.00
            );
            """;
        String transactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                account_id INTEGER NOT NULL REFERENCES accounts(id),
                counterparty_id INTEGER REFERENCES accounts(id),
                type TEXT NOT NULL CHECK (type IN ('DEPOSIT','WITHDRAW','TRANSFER_IN','TRANSFER_OUT')),
                amount NUMERIC(10, 2) NOT NULL,
                balance_after NUMERIC(10, 2) NOT NULL,
                created_at TEXT NOT NULL DEFAULT (datetime('now'))
            );
            """;
        String txIndex = "CREATE INDEX IF NOT EXISTS idx_tx_account_created ON transactions(account_id, created_at DESC);";

        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(accounts);
            s.execute(transactions);
            s.execute(txIndex);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to init DB", e);
        }
    }
}
