package motocare.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import motocare.dao.DaoException;
import motocare.dao.RestokDao;
import motocare.model.Restok;
import motocare.util.DatabaseConnection;

public class JdbcRestokDao implements RestokDao {
    private static final String BASE_SELECT =
            "SELECT id_restok, no_restok, id_suku_cadang, id_pengguna, tanggal_restok, "
                    + "supplier, jumlah_masuk, harga_beli_satuan, total_beli FROM restok";

    @Override
    public Optional<Restok> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_restok = ?";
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
            throw new DaoException("Gagal mencari data restok berdasarkan ID: " + id, e);
        }
    }

    @Override
    public Optional<Restok> findByNoRestok(String noRestok) {
        String sql = BASE_SELECT + " WHERE no_restok = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noRestok);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari data restok berdasarkan no restok: " + noRestok, e);
        }
    }

    @Override
    public List<Restok> findAll() {
        String sql = BASE_SELECT + " ORDER BY tanggal_restok DESC, id_restok DESC";
        List<Restok> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil semua data restok", e);
        }
    }

    @Override
    public List<Restok> findBySukuCadangId(int sukuCadangId) {
        String sql = BASE_SELECT + " WHERE id_suku_cadang = ? ORDER BY tanggal_restok DESC, id_restok DESC";
        List<Restok> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sukuCadangId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil riwayat restok suku cadang ID: " + sukuCadangId, e);
        }
    }

    @Override
    public Restok insert(Restok restok) {
        String sql = "INSERT INTO restok "
                + "(no_restok, id_suku_cadang, id_pengguna, tanggal_restok, supplier, "
                + "jumlah_masuk, harga_beli_satuan, total_beli) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime tanggalRestok = restok.getTanggalRestok() != null
                ? restok.getTanggalRestok() : LocalDateTime.now();
        BigDecimal hargaBeliSatuan = restok.getHargaBeliSatuan() != null
                ? restok.getHargaBeliSatuan() : BigDecimal.ZERO;
        BigDecimal totalBeli = restok.getTotalBeli() != null
                ? restok.getTotalBeli()
                : hargaBeliSatuan.multiply(BigDecimal.valueOf(restok.getJumlahMasuk()));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, restok.getNoRestok());
            ps.setInt(2, restok.getSukuCadangId());
            ps.setInt(3, restok.getPenggunaId());
            ps.setTimestamp(4, Timestamp.valueOf(tanggalRestok));
            ps.setString(5, restok.getSupplier());
            ps.setInt(6, restok.getJumlahMasuk());
            ps.setBigDecimal(7, hargaBeliSatuan);
            ps.setBigDecimal(8, totalBeli);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    restok.setId(keys.getInt(1));
                }
            }
            restok.setTanggalRestok(tanggalRestok);
            restok.setHargaBeliSatuan(hargaBeliSatuan);
            restok.setTotalBeli(totalBeli);
            return restok;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan data restok: " + restok.getNoRestok(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM restok WHERE id_restok = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus data restok ID: " + id, e);
        }
    }

    private Restok mapRow(ResultSet rs) throws SQLException {
        Timestamp tsRestok = rs.getTimestamp("tanggal_restok");
        return new Restok(
                rs.getInt("id_restok"),
                rs.getString("no_restok"),
                rs.getInt("id_suku_cadang"),
                rs.getInt("id_pengguna"),
                tsRestok != null ? tsRestok.toLocalDateTime() : null,
                rs.getString("supplier"),
                rs.getInt("jumlah_masuk"),
                rs.getBigDecimal("harga_beli_satuan"),
                rs.getBigDecimal("total_beli")
        );
    }
}