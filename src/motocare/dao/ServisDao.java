package motocare.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import motocare.model.Servis;

public interface ServisDao {
    Optional<Servis> findById(int id);
    Optional<Servis> findByNoServis(String noServis);
    List<Servis> findAll();
    List<Servis> findByStatusServis(String statusServis);
    List<Servis> findByStatusBayar(String statusBayar);
    List<Servis> findByPelangganId(int pelangganId);
    Servis insert(Servis servis);
    boolean update(Servis servis);
    boolean updateStatusServis(int id, String statusServis);
    boolean updateTotalBiaya(int id, BigDecimal totalBiaya);
    boolean updatePembayaran(int id, String statusBayar, BigDecimal jumlahBayar,
                             BigDecimal kembalian, LocalDateTime tanggalBayar);
    boolean delete(int id);
}