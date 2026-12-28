package motocare;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import motocare.util.DatabaseConnection;

public class Main {
    private static final String[] EXPECTED_TABLES = {
        "pengguna",
        "pelanggan",
        "suku_cadang",
        "servis",
        "detail_servis",
        "restok"
    };

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL Connector/J tidak ditemukan di classpath.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Koneksi BERHASIL -> " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("URL: " + meta.getURL());

            for (String table : EXPECTED_TABLES) {
                int count = countRows(conn, table);
                System.out.printf("  - %-14s : %d baris%n", table, count);
            }
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
        }
    }

    private static int countRows(Connection conn, String tableName) throws SQLException {
        // Nama tabel divalidasi terhadap whitelist EXPECTED_TABLES agar aman
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}