package motocare.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import motocare.dao.DaoException;
import motocare.dao.ServisDao;
import motocare.model.Servis;
import motocare.util.DatabaseConnection;

public class JdbcServisDao implements ServisDao {
    private static final String BASE_SELECT =
            "SELECT id_servis, no_servis, id_pelanggan, id_pengguna, tanggal_masuk, keluhan, "
                    + "biaya_jasa, total_biaya, status_servis, status_bayar, "
                    + "jumlah_bayar, kembalian, tanggal_bayar FROM servis";

    @Override
    public Optional<Servis> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_servis = ?";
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
            throw new DaoException("Gagal mencari servis berdasarkan ID: " + id, e);
        }
    }

    @Override
    public Optional<Servis> findByNoServis(String noServis) {
        String sql = BASE_SELECT + " WHERE no_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noServis);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari servis berdasarkan no servis: " + noServis, e);
        }
    }

    @Override
    public List<Servis> findAll() {
        String sql = BASE_SELECT + " ORDER BY tanggal_masuk DESC, id_servis DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil semua data servis", e);
        }
    }

    @Override
    public List<Servis> findByStatusServis(String statusServis) {
        String sql = BASE_SELECT + " WHERE status_servis = ? ORDER BY tanggal_masuk DESC, id_servis DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusServis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil data servis berdasarkan status: " + statusServis, e);
        }
    }

    @Override
    public List<Servis> findByStatusBayar(String statusBayar) {
        String sql = BASE_SELECT + " WHERE status_bayar = ? ORDER BY tanggal_masuk DESC, id_servis DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBayar);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil data servis berdasarkan status bayar: " + statusBayar, e);
        }
    }

    @Override
    public List<Servis> findByPelangganId(int pelangganId) {
        String sql = BASE_SELECT + " WHERE id_pelanggan = ? ORDER BY tanggal_masuk DESC, id_servis DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pelangganId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil riwayat servis pelanggan ID: " + pelangganId, e);
        }
    }

    @Override
    public Servis insert(Servis servis) {
        String sql = "INSERT INTO servis "
                + "(no_servis, id_pelanggan, id_pengguna, tanggal_masuk, keluhan, "
                + "biaya_jasa, total_biaya, status_servis, status_bayar, "
                + "jumlah_bayar, kembalian, tanggal_bayar) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime tanggalMasuk = servis.getTanggalMasuk() != null
                ? servis.getTanggalMasuk() : LocalDateTime.now();
        BigDecimal biayaJasa = servis.getBiayaJasa() != null ? servis.getBiayaJasa() : BigDecimal.ZERO;
        BigDecimal totalBiaya = servis.getTotalBiaya() != null ? servis.getTotalBiaya() : BigDecimal.ZERO;
        String statusServis = (servis.getStatusServis() == null || servis.getStatusServis().isBlank())
                ? "MENUNGGU" : servis.getStatusServis();
        String statusBayar = (servis.getStatusBayar() == null || servis.getStatusBayar().isBlank())
                ? "BELUM_LUNAS" : servis.getStatusBayar();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, servis.getNoServis());
            ps.setInt(2, servis.getPelangganId());
            ps.setInt(3, servis.getPenggunaId());
            ps.setTimestamp(4, Timestamp.valueOf(tanggalMasuk));
            ps.setString(5, servis.getKeluhan());
            ps.setBigDecimal(6, biayaJasa);
            ps.setBigDecimal(7, totalBiaya);
            ps.setString(8, statusServis);
            ps.setString(9, statusBayar);
            setNullableBigDecimal(ps, 10, servis.getJumlahBayar());
            setNullableBigDecimal(ps, 11, servis.getKembalian());
            setNullableTimestamp(ps, 12, servis.getTanggalBayar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    servis.setId(keys.getInt(1));
                }
            }
            servis.setTanggalMasuk(tanggalMasuk);
            servis.setBiayaJasa(biayaJasa);
            servis.setTotalBiaya(totalBiaya);
            servis.setStatusServis(statusServis);
            servis.setStatusBayar(statusBayar);
            return servis;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan servis: " + servis.getNoServis(), e);
        }
    }

    @Override
    public boolean update(Servis servis) {
        String sql = "UPDATE servis SET no_servis = ?, id_pelanggan = ?, id_pengguna = ?, "
                + "tanggal_masuk = ?, keluhan = ?, biaya_jasa = ?, total_biaya = ?, "
                + "status_servis = ?, status_bayar = ?, jumlah_bayar = ?, kembalian = ?, "
                + "tanggal_bayar = ? WHERE id_servis = ?";
        LocalDateTime tanggalMasuk = servis.getTanggalMasuk() != null
                ? servis.getTanggalMasuk() : LocalDateTime.now();
        BigDecimal biayaJasa = servis.getBiayaJasa() != null ? servis.getBiayaJasa() : BigDecimal.ZERO;
        BigDecimal totalBiaya = servis.getTotalBiaya() != null ? servis.getTotalBiaya() : BigDecimal.ZERO;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, servis.getNoServis());
            ps.setInt(2, servis.getPelangganId());
            ps.setInt(3, servis.getPenggunaId());
            ps.setTimestamp(4, Timestamp.valueOf(tanggalMasuk));
            ps.setString(5, servis.getKeluhan());
            ps.setBigDecimal(6, biayaJasa);
            ps.setBigDecimal(7, totalBiaya);
            ps.setString(8, servis.getStatusServis());
            ps.setString(9, servis.getStatusBayar());
            setNullableBigDecimal(ps, 10, servis.getJumlahBayar());
            setNullableBigDecimal(ps, 11, servis.getKembalian());
            setNullableTimestamp(ps, 12, servis.getTanggalBayar());
            ps.setInt(13, servis.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui data servis ID: " + servis.getId(), e);
        }
    }

    @Override
    public boolean updateStatusServis(int id, String statusServis) {
        String sql = "UPDATE servis SET status_servis = ? WHERE id_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusServis);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui status servis ID: " + id, e);
        }
    }

    @Override
    public boolean updateTotalBiaya(int id, BigDecimal totalBiaya) {
        String sql = "UPDATE servis SET total_biaya = ? WHERE id_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, totalBiaya != null ? totalBiaya : BigDecimal.ZERO);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui total biaya servis ID: " + id, e);
        }
    }

    @Override
    public boolean updatePembayaran(int id, String statusBayar, BigDecimal jumlahBayar,
                                    BigDecimal kembalian, LocalDateTime tanggalBayar) {
        String sql = "UPDATE servis SET status_bayar = ?, jumlah_bayar = ?, kembalian = ?, "
                + "tanggal_bayar = ? WHERE id_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBayar);
            setNullableBigDecimal(ps, 2, jumlahBayar);
            setNullableBigDecimal(ps, 3, kembalian);
            setNullableTimestamp(ps, 4, tanggalBayar);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui pembayaran servis ID: " + id, e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM servis WHERE id_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus servis ID: " + id, e);
        }
    }

    private void setNullableBigDecimal(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value != null) {
            ps.setBigDecimal(index, value);
        } else {
            ps.setNull(index, Types.DECIMAL);
        }
    }

    private void setNullableTimestamp(PreparedStatement ps, int index, LocalDateTime value) throws SQLException {
        if (value != null) {
            ps.setTimestamp(index, Timestamp.valueOf(value));
        } else {
            ps.setNull(index, Types.TIMESTAMP);
        }
    }

    private Servis mapRow(ResultSet rs) throws SQLException {
        Timestamp tsMasuk = rs.getTimestamp("tanggal_masuk");
        Timestamp tsBayar = rs.getTimestamp("tanggal_bayar");
        return new Servis(
                rs.getInt("id_servis"),
                rs.getString("no_servis"),
                rs.getInt("id_pelanggan"),
                rs.getInt("id_pengguna"),
                tsMasuk != null ? tsMasuk.toLocalDateTime() : null,
                rs.getString("keluhan"),
                rs.getBigDecimal("biaya_jasa"),
                rs.getBigDecimal("total_biaya"),
                rs.getString("status_servis"),
                rs.getString("status_bayar"),
                rs.getBigDecimal("jumlah_bayar"),
                rs.getBigDecimal("kembalian"),
                tsBayar != null ? tsBayar.toLocalDateTime() : null
        );
    }
}