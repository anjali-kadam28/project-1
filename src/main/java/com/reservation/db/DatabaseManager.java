package com.reservation.db;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String DB_PATH = Path.of("reservation_system.db").toAbsolutePath().toString();
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        login_id TEXT UNIQUE NOT NULL,
                        password TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS trains (
                        train_no TEXT PRIMARY KEY,
                        train_name TEXT NOT NULL
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS reservations (
                        pnr TEXT PRIMARY KEY,
                        passenger_name TEXT NOT NULL,
                        age INTEGER NOT NULL,
                        gender TEXT NOT NULL,
                        class_type TEXT NOT NULL,
                        journey_date TEXT NOT NULL,
                        source TEXT NOT NULL,
                        destination TEXT NOT NULL,
                        train_no TEXT NOT NULL,
                        train_name TEXT NOT NULL,
                        created_by TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'BOOKED',
                        created_at TEXT NOT NULL,
                        cancelled_at TEXT,
                        FOREIGN KEY (train_no) REFERENCES trains(train_no)
                    )
                    """);

            seedDefaultUser(conn);
            seedTrains(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private static void seedDefaultUser(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE login_id = ?";
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, "admin");
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }

        String insertSql = "INSERT INTO users(login_id, password) VALUES(?, ?)";
        try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
            insert.setString(1, "admin");
            insert.setString(2, "admin123");
            insert.executeUpdate();
        }
    }

    private static void seedTrains(Connection conn) throws SQLException {
        String[][] trainData = {
                {"12002", "Shatabdi Express"},
                {"12951", "Mumbai Rajdhani"},
                {"12301", "Howrah Rajdhani"},
                {"12627", "Karnataka Express"},
                {"12839", "Chennai Mail"},
                {"12424", "Dibrugarh Rajdhani"},
                {"12295", "Sanghamitra SF Express"},
                {"12622", "Tamil Nadu Express"},
                {"12230", "Lucknow Mail"},
                {"12904", "Golden Temple Mail"}
        };

        String upsertSql = """
                INSERT INTO trains(train_no, train_name)
                VALUES(?, ?)
                ON CONFLICT(train_no) DO UPDATE SET train_name = excluded.train_name
                """;

        try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
            for (String[] train : trainData) {
                ps.setString(1, train[0]);
                ps.setString(2, train[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
