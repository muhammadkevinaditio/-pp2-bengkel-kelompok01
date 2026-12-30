package motocare.service;

import java.util.List;
import java.util.Optional;
import motocare.dao.PelangganDao;
import motocare.model.Pelanggan;
import motocare.util.ValidationUtil;

public class PelangganService {
    private final PelangganDao pelangganDao;

    public PelangganService(PelangganDao pelangganDao) {
        if (pelangganDao == null) {
            throw new IllegalArgumentException("PelangganDao tidak boleh null.");
        }
        this.pelangganDao = pelangganDao;
    }

    public List<Pelanggan> getAll() {
        return pelangganDao.findAll();
    }

    public Pelanggan getById(int id) {
        return pelangganDao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Pelanggan dengan ID " + id + " tidak ditemukan."));
    }

    public Optional<Pelanggan> findByNoPolisi(String noPolisi) {
        if (ValidationUtil.isBlank(noPolisi)) {
            return Optional.empty();
        }
        return pelangganDao.findByNoPolisi(noPolisi.trim().toUpperCase());
    }

    public List<Pelanggan> search(String keyword) {
        if (ValidationUtil.isBlank(keyword)) {
            return pelangganDao.findAll();
        }
        return pelangganDao.searchByKeyword(keyword.trim());
    }

    public Pelanggan tambah(String nama, String noTelepon, String noPolisi, String tipeMotor) {
        String validNama = validateRequiredText(nama, "Nama pelanggan", 100);
        String validTelp = validateRequiredText(noTelepon, "Nomor telepon", 20);
        String validNopol = validateRequiredText(noPolisi, "Nomor polisi", 15).toUpperCase();
        String validMotor = validateRequiredText(tipeMotor, "Tipe motor", 60);

        if (pelangganDao.findByNoPolisi(validNopol).isPresent()) {
            throw new IllegalArgumentException("Nomor polisi '" + validNopol + "' sudah terdaftar.");
        }

        Pelanggan pelanggan = new Pelanggan(0, validNama, validTelp, validNopol, validMotor);
        return pelangganDao.insert(pelanggan);
    }

    public Pelanggan update(int id, String nama, String noTelepon, String noPolisi, String tipeMotor) {
        getById(id);

        String validNama = validateRequiredText(nama, "Nama pelanggan", 100);
        String validTelp = validateRequiredText(noTelepon, "Nomor telepon", 20);
        String validNopol = validateRequiredText(noPolisi, "Nomor polisi", 15).toUpperCase();
        String validMotor = validateRequiredText(tipeMotor, "Tipe motor", 60);

        Optional<Pelanggan> duplicate = pelangganDao.findByNoPolisi(validNopol);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new IllegalArgumentException("Nomor polisi '" + validNopol + "' sudah digunakan pelanggan lain.");
        }

        Pelanggan updated = new Pelanggan(id, validNama, validTelp, validNopol, validMotor);
        if (!pelangganDao.update(updated)) {
            throw new IllegalStateException("Gagal memperbarui data pelanggan.");
        }
        return updated;
    }

    public void hapus(int id) {
        getById(id);
        if (!pelangganDao.delete(id)) {
            throw new IllegalStateException("Gagal menghapus data pelanggan.");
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
}