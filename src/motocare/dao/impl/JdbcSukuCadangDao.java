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
import motocare.dao.SukuCadangDao;
import motocare.model.SukuCadang;
import motocare.util.DatabaseConnection;

public class JdbcSukuCadangDao implements SukuCadangDao {
    private static final String BASE_SELECT =
            "SELECT id_suku_cadang, kode_barang, nama_barang, harga_jual, stok, stok_minimum FROM suku_cadang";

    @Override
    public Optional<SukuCadang> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_suku_cadang = ?";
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
            throw new DaoException("Gagal mencari suku cadang berdasarkan ID: " + id, e);
        }
    }

    @Override
    public Optional<SukuCadang> findByKodeBarang(String kodeBarang) {
        String sql = BASE_SELECT + " WHERE kode_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari suku cadang berdasarkan kode barang: " + kodeBarang, e);
        }
    }

    @Override
    public List<SukuCadang> findAll() {
        String sql = BASE_SELECT + " ORDER BY id_suku_cadang ASC";
        List<SukuCadang> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil semua data suku cadang", e);
        }
    }

    @Override
    public List<SukuCadang> findStokMenipis() {
        String sql = BASE_SELECT + " WHERE stok <= stok_minimum ORDER BY stok ASC, nama_barang ASC";
        List<SukuCadang> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil data suku cadang stok menipis", e);
        }
    }

    @Override
    public List<SukuCadang> searchByNama(String keyword) {
        String sql = BASE_SELECT + " WHERE nama_barang LIKE ? ORDER BY nama_barang ASC";
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<SukuCadang> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari suku cadang dengan kata kunci: " + keyword, e);
        }
    }

    @Override
    public SukuCadang insert(SukuCadang sukuCadang) {
        String sql = "INSERT INTO suku_cadang (kode_barang, nama_barang, harga_jual, stok, stok_minimum) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sukuCadang.getKodeBarang());
            ps.setString(2, sukuCadang.getNamaBarang());
            ps.setBigDecimal(3, sukuCadang.getHargaJual());
            ps.setInt(4, sukuCadang.getStok());
            ps.setInt(5, sukuCadang.getStokMinimum());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    sukuCadang.setId(keys.getInt(1));
                }
            }
            return sukuCadang;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan suku cadang: " + sukuCadang.getKodeBarang(), e);
        }
    }

    @Override
    public boolean update(SukuCadang sukuCadang) {
        String sql = "UPDATE suku_cadang SET kode_barang = ?, nama_barang = ?, harga_jual = ?, "
                + "stok = ?, stok_minimum = ? WHERE id_suku_cadang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sukuCadang.getKodeBarang());
            ps.setString(2, sukuCadang.getNamaBarang());
            ps.setBigDecimal(3, sukuCadang.getHargaJual());
            ps.setInt(4, sukuCadang.getStok());
            ps.setInt(5, sukuCadang.getStokMinimum());
            ps.setInt(6, sukuCadang.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui suku cadang ID: " + sukuCadang.getId(), e);
        }
    }

    @Override
    public boolean updateStok(int id, int stokBaru) {
        String sql = "UPDATE suku_cadang SET stok = ? WHERE id_suku_cadang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui stok suku cadang ID: " + id, e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM suku_cadang WHERE id_suku_cadang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus suku cadang ID: " + id, e);
        }
    }

    private SukuCadang mapRow(ResultSet rs) throws SQLException {
        return new SukuCadang(
                rs.getInt("id_suku_cadang"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getBigDecimal("harga_jual"),
                rs.getInt("stok"),
                rs.getInt("stok_minimum")
        );
    }
}