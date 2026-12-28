package motocare.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import motocare.dao.DaoException;
import motocare.dao.PenggunaDao;
import motocare.model.Admin;
import motocare.model.Kasir;
import motocare.model.Pengguna;
import motocare.util.DatabaseConnection;

public class JdbcPenggunaDao implements PenggunaDao {
    private static final String BASE_SELECT =
            "SELECT id_pengguna, username, password_hash, nama_lengkap, role FROM pengguna";

    @Override
    public Optional<Pengguna> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari pengguna berdasarkan ID: " + id, e);
        }
    }

    @Override
    public Optional<Pengguna> findByUsername(String username) {
        String sql = BASE_SELECT + " WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari pengguna berdasarkan username: " + username, e);
        }
    }

    @Override
    public List<Pengguna> findAll() {
        String sql = BASE_SELECT + " ORDER BY id_pengguna ASC";
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil semua data pengguna", e);
        }
    }

    @Override
    public Pengguna insert(Pengguna pengguna) {
        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, pengguna.getPasswordHash());
            ps.setString(3, pengguna.getNamaLengkap());
            ps.setString(4, pengguna.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pengguna.setId(keys.getInt(1));
                }
            }
            return pengguna;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan pengguna: " + pengguna.getUsername(), e);
        }
    }

    @Override
    public boolean update(Pengguna pengguna) {
        String sql = "UPDATE pengguna SET username = ?, nama_lengkap = ?, role = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, pengguna.getNamaLengkap());
            ps.setString(3, pengguna.getRole());
            ps.setInt(4, pengguna.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui data pengguna ID: " + pengguna.getId(), e);
        }
    }

    @Override
    public boolean updatePassword(int id, String passwordHash) {
        String sql = "UPDATE pengguna SET password_hash = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui password pengguna ID: " + id, e);
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pengguna");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        String namaLengkap = rs.getString("nama_lengkap");
        String role = rs.getString("role");

        if ("ADMIN".equalsIgnoreCase(role)) {
            return new Admin(id, username, passwordHash, namaLengkap);
        } else if ("KASIR".equalsIgnoreCase(role)) {
            return new Kasir(id, username, passwordHash, namaLengkap);
        }
        throw new DaoException("Role pengguna tidak dikenal: " + role);
    }
}