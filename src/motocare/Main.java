package motocare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import motocare.util.DatabaseConnection;
import motocare.view.AppServices;
import motocare.view.LoginFrame;
import motocare.view.MainFrame;

public class Main {
    private static final String[] EXPECTED_TABLES = {
        "pengguna", "pelanggan", "suku_cadang", "servis", "detail_servis", "restok"
    };

    public static void main(String[] args) {
        if (args.length > 0 && "--check-db".equalsIgnoreCase(args[0])) {
            checkDatabase();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan Look and Feel default jika sistem gagal dimuat
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DatabaseConnection.getConnection()) {
                    if (!conn.isValid(3)) {
                        throw new SQLException("Koneksi database tidak valid.");
                    }
                }
            } catch (Exception ex) {
                String msg = "Gagal terhubung ke database MySQL (db_motocare).\n"
                    + "Pastikan MySQL aktif dan file config/db.properties sudah benar.\n\n"
                    + "Detail: " + ex.getMessage();
                System.err.println(msg);
                JOptionPane.showMessageDialog(null, msg, "Error Koneksi Database", JOptionPane.ERROR_MESSAGE);
                return;
            }

            AppServices services = new AppServices();
            showLogin(services);
        });
    }

    private static void showLogin(AppServices services) {
        LoginFrame loginFrame = new LoginFrame(services, user -> {
            MainFrame mainFrame = new MainFrame(services, user, () -> showLogin(services));
            mainFrame.setVisible(true);
        });
        loginFrame.setVisible(true);
    }

    private static void checkDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Koneksi BERHASIL -> " + conn.getMetaData().getDatabaseProductName()
                + " " + conn.getMetaData().getDatabaseProductVersion());
            System.out.println("URL: " + conn.getMetaData().getURL());
            for (String table : EXPECTED_TABLES) {
                System.out.printf(" - %-14s : %d baris%n", table, countRows(conn, table));
            }
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
        }
    }

    private static int countRows(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
