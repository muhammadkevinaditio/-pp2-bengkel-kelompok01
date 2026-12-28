package motocare.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final String CONFIG_PATH = "config/db.properties";
    private static final Properties PROPS = new Properties();
    private static boolean loaded = false;

    private DatabaseConnection() {}

    private static synchronized void loadConfig() throws SQLException {
        if (loaded) {
            return;
        }
        Path path = Path.of(CONFIG_PATH);
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                PROPS.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal membaca " + CONFIG_PATH, e);
            }
        } else {
            try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new SQLException("File konfigurasi " + CONFIG_PATH + " tidak ditemukan.");
                }
                PROPS.load(in);
            } catch (IOException e) {
                throw new SQLException("Gagal memuat db.properties dari classpath.", e);
            }
        }
        loaded = true;
    }

    public static Connection getConnection() throws SQLException {
        loadConfig();
        String url = PROPS.getProperty("db.url", "").trim();
        String user = PROPS.getProperty("db.username", "").trim();
        String password = PROPS.getProperty("db.password", "");

        if (url.isEmpty() || user.isEmpty()) {
            throw new SQLException("db.url atau db.username belum diisi di config/db.properties.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}