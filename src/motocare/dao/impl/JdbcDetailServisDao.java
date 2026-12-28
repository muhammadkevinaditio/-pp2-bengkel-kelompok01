package motocare.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import motocare.dao.DaoException;
import motocare.dao.DetailServisDao;
import motocare.model.DetailServis;
import motocare.util.DatabaseConnection;

public class JdbcDetailServisDao implements DetailServisDao {
    private static final String BASE_SELECT =
            "SELECT id_detail, id_servis, id_suku_cadang, jumlah, harga_satuan, subtotal "
                    + "FROM detail_servis";

    @Override
    public Optional<DetailServis> findById(int id) {
        String sql = BASE_SELECT + " WHERE id_detail = ?";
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
            throw new DaoException("Gagal mencari detail servis berdasarkan ID: " + id, e);
        }
    }

    @Override
    public List<DetailServis> findByServisId(int servisId) {
        String sql = BASE_SELECT + " WHERE id_servis = ? ORDER BY id_detail ASC";
        List<DetailServis> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal mengambil detail servis untuk ID servis: " + servisId, e);
        }
    }

    @Override
    public DetailServis insert(DetailServis detailServis) {
        String sql = "INSERT INTO detail_servis (id_servis, id_suku_cadang, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        BigDecimal hargaSatuan = detailServis.getHargaSatuan() != null
                ? detailServis.getHargaSatuan() : BigDecimal.ZERO;
        BigDecimal subtotal = detailServis.getSubtotal() != null
                ? detailServis.getSubtotal()
                : hargaSatuan.multiply(BigDecimal.valueOf(detailServis.getJumlah()));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detailServis.getServisId());
            ps.setInt(2, detailServis.getSukuCadangId());
            ps.setInt(3, detailServis.getJumlah());
            ps.setBigDecimal(4, hargaSatuan);
            ps.setBigDecimal(5, subtotal);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    detailServis.setId(keys.getInt(1));
                }
            }
            detailServis.setHargaSatuan(hargaSatuan);
            detailServis.setSubtotal(subtotal);
            return detailServis;
        } catch (SQLException e) {
            throw new DaoException("Gagal menambahkan detail servis untuk ID servis: "
                    + detailServis.getServisId(), e);
        }
    }

    @Override
    public boolean update(DetailServis detailServis) {
        String sql = "UPDATE detail_servis SET id_servis = ?, id_suku_cadang = ?, "
                + "jumlah = ?, harga_satuan = ?, subtotal = ? WHERE id_detail = ?";
        BigDecimal hargaSatuan = detailServis.getHargaSatuan() != null
                ? detailServis.getHargaSatuan() : BigDecimal.ZERO;
        BigDecimal subtotal = detailServis.getSubtotal() != null
                ? detailServis.getSubtotal()
                : hargaSatuan.multiply(BigDecimal.valueOf(detailServis.getJumlah()));

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detailServis.getServisId());
            ps.setInt(2, detailServis.getSukuCadangId());
            ps.setInt(3, detailServis.getJumlah());
            ps.setBigDecimal(4, hargaSatuan);
            ps.setBigDecimal(5, subtotal);
            ps.setInt(6, detailServis.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui detail servis ID: " + detailServis.getId(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM detail_servis WHERE id_detail = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus detail servis ID: " + id, e);
        }
    }

    @Override
    public boolean deleteByServisId(int servisId) {
        String sql = "DELETE FROM detail_servis WHERE id_servis = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus seluruh detail untuk ID servis: " + servisId, e);
        }
    }

    private DetailServis mapRow(ResultSet rs) throws SQLException {
        return new DetailServis(
                rs.getInt("id_detail"),
                rs.getInt("id_servis"),
                rs.getInt("id_suku_cadang"),
                rs.getInt("jumlah"),
                rs.getBigDecimal("harga_satuan"),
                rs.getBigDecimal("subtotal")
        );
    }
}