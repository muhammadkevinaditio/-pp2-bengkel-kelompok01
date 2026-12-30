package motocare.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import motocare.dao.SukuCadangDao;
import motocare.model.SukuCadang;
import motocare.util.ValidationUtil;

public class SukuCadangService {
    private final SukuCadangDao sukuCadangDao;

    public SukuCadangService(SukuCadangDao sukuCadangDao) {
        if (sukuCadangDao == null) {
            throw new IllegalArgumentException("SukuCadangDao tidak boleh null.");
        }
        this.sukuCadangDao = sukuCadangDao;
    }

    public List<SukuCadang> getAll() {
        return sukuCadangDao.findAll();
    }

    public List<SukuCadang> getStokMenipis() {
        return sukuCadangDao.findStokMenipis();
    }

    public SukuCadang getById(int id) {
        return sukuCadangDao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Suku cadang dengan ID " + id + " tidak ditemukan."));
    }

    public Optional<SukuCadang> findByKodeBarang(String kodeBarang) {
        if (ValidationUtil.isBlank(kodeBarang)) {
            return Optional.empty();
        }
        return sukuCadangDao.findByKodeBarang(kodeBarang.trim().toUpperCase());
    }

    public List<SukuCadang> searchByNama(String keyword) {
        if (ValidationUtil.isBlank(keyword)) {
            return sukuCadangDao.findAll();
        }
        return sukuCadangDao.searchByNama(keyword.trim());
    }

    public SukuCadang tambah(String kodeBarang, String namaBarang, BigDecimal hargaJual,
                             int stok, int stokMinimum) {
        String validKode = validateRequiredText(kodeBarang, "Kode barang", 20).toUpperCase();
        String validNama = validateRequiredText(namaBarang, "Nama barang", 100);
        BigDecimal validHarga = validateNonNegativeMoney(hargaJual, "Harga jual");
        validateNonNegativeInt(stok, "Stok");
        validateNonNegativeInt(stokMinimum, "Stok minimum");

        if (sukuCadangDao.findByKodeBarang(validKode).isPresent()) {
            throw new IllegalArgumentException("Kode barang '" + validKode + "' sudah terdaftar.");
        }

        SukuCadang item = new SukuCadang(0, validKode, validNama, validHarga, stok, stokMinimum);
        return sukuCadangDao.insert(item);
    }

    public SukuCadang update(int id, String kodeBarang, String namaBarang, BigDecimal hargaJual,
                             int stok, int stokMinimum) {
        getById(id);

        String validKode = validateRequiredText(kodeBarang, "Kode barang", 20).toUpperCase();
        String validNama = validateRequiredText(namaBarang, "Nama barang", 100);
        BigDecimal validHarga = validateNonNegativeMoney(hargaJual, "Harga jual");
        validateNonNegativeInt(stok, "Stok");
        validateNonNegativeInt(stokMinimum, "Stok minimum");

        Optional<SukuCadang> duplicate = sukuCadangDao.findByKodeBarang(validKode);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new IllegalArgumentException("Kode barang '" + validKode + "' sudah digunakan item lain.");
        }

        SukuCadang updated = new SukuCadang(id, validKode, validNama, validHarga, stok, stokMinimum);
        if (!sukuCadangDao.update(updated)) {
            throw new IllegalStateException("Gagal memperbarui data suku cadang.");
        }
        return updated;
    }

    public void ubahStok(int id, int stokBaru) {
        getById(id);
        validateNonNegativeInt(stokBaru, "Stok");
        if (!sukuCadangDao.updateStok(id, stokBaru)) {
            throw new IllegalStateException("Gagal memperbarui stok suku cadang.");
        }
    }

    public void hapus(int id) {
        getById(id);
        if (!sukuCadangDao.delete(id)) {
            throw new IllegalStateException("Gagal menghapus data suku cadang.");
        }
    }

    private String validateRequiredText(String raw, String fieldName, int maxLength) {
        if (ValidationUtil.isBlank(raw)) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " maksimal " + maxLength + " karakter.");
        }
        return trimmed;
    }

    private BigDecimal validateNonNegativeMoney(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " tidak boleh negatif.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateNonNegativeInt(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " tidak boleh negatif.");
        }
    }
}