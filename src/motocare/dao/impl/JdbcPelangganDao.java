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
import motocare.dao.PelangganDao;
import motocare.model.Pelanggan;
import motocare.util.DatabaseConnection;

public class JdbcPelangganDao implements PelangganDao {
    private static final String BASE_SELECT =
            "SELECT id_pelanggan, nama, no_telepon, no_polisi, tipe_motor FROM pelanggan";

    @Override
    public Optional<Pelanggan> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_pelanggan = ?";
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
            throw new DaoException("Gagal mencari pelanggan berdasarkan ID: " + id, e);
        }
    }

    @Override
    public Optional<Pelanggan> findByNoPolisi(String noPolisi) {
        String sql = BASE_SELECT + " WHERE no_polisi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noPolisi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari pelanggan berdasarkan no polisi: " + noPolisi, e);
        }
    }

    @Override
    public List<Pelanggan> findAll() {
        String sql = BASE_SELECT + " ORDER BY id_pelanggan ASC";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil semua data pelanggan", e);
        }
    }

    @Override
    public List<Pelanggan> searchByKeyword(String keyword) {
        String sql = BASE_SELECT
                + " WHERE nama LIKE ? OR no_polisi LIKE ? OR no_telepon LIKE ? OR tipe_motor LIKE ?"
                + " ORDER BY nama ASC";
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari pelanggan dengan kata kunci: " + keyword, e);
        }
    }

    @Override
    public Pelanggan insert(Pelanggan pelanggan) {
        String sql = "INSERT INTO pelanggan (nama, no_telepon, no_polisi, tipe_motor) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getNoPolisi());
            ps.setString(4, pelanggan.getTipeMotor());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pelanggan.setId(keys.getInt(1));
                }
            }
            return pelanggan;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan pelanggan: " + pelanggan.getNama(), e);
        }
    }

    @Override
    public boolean update(Pelanggan pelanggan) {
        String sql = "UPDATE pelanggan SET nama = ?, no_telepon = ?, no_polisi = ?, tipe_motor = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pelanggan.getNama());
            ps.setString(2, pelanggan.getNoTelepon());
            ps.setString(3, pelanggan.getNoPolisi());
            ps.setString(4, pelanggan.getTipeMotor());
            ps.setInt(5, pelanggan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui pelanggan ID: " + pelanggan.getId(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus pelanggan ID: " + id, e);
        }
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getString("nama"),
                rs.getString("no_telepon"),
                rs.getString("no_polisi"),
                rs.getString("tipe_motor")
        );
    }
}