package motocare.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import motocare.dao.PenggunaDao;
import motocare.dao.RestokDao;
import motocare.dao.SukuCadangDao;
import motocare.model.Restok;
import motocare.model.SukuCadang;
import motocare.util.ValidationUtil;

public class RestokService {
    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");

    private final RestokDao restokDao;
    private final SukuCadangDao sukuCadangDao;
    private final PenggunaDao penggunaDao;

    public RestokService(RestokDao restokDao, SukuCadangDao sukuCadangDao, PenggunaDao penggunaDao) {
        if (restokDao == null || sukuCadangDao == null || penggunaDao == null) {
            throw new IllegalArgumentException("Semua DAO pada RestokService tidak boleh null.");
        }
        this.restokDao = restokDao;
        this.sukuCadangDao = sukuCadangDao;
        this.penggunaDao = penggunaDao;
    }

    public List<Restok> getAll() {
        return restokDao.findAll();
    }

    public Restok getById(int id) {
        return restokDao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Data restok dengan ID " + id + " tidak ditemukan."));
    }

    public Optional<Restok> findByNoRestok(String noRestok) {
        if (ValidationUtil.isBlank(noRestok)) {
            return Optional.empty();
        }
        return restokDao.findByNoRestok(noRestok.trim().toUpperCase());
    }

    public List<Restok> getBySukuCadangId(int sukuCadangId) {
        return restokDao.findBySukuCadangId(sukuCadangId);
    }

    public Restok catatRestok(String noRestok, int sukuCadangId, int penggunaId,
                              String supplier, int jumlahMasuk, BigDecimal hargaBeliSatuan) {
        String validNo = ValidationUtil.isBlank(noRestok)
            ? generateNoRestok()
            : noRestok.trim().toUpperCase();
        if (validNo.length() > 20) {
            throw new IllegalArgumentException("Nomor restok maksimal 20 karakter.");
        }
        if (restokDao.findByNoRestok(validNo).isPresent()) {
            throw new IllegalArgumentException("Nomor restok '" + validNo + "' sudah digunakan.");
        }

        if (ValidationUtil.isBlank(supplier)) {
            throw new IllegalArgumentException("Nama supplier wajib diisi.");
        }
        String validSupplier = supplier.trim();
        if (validSupplier.length() > 100) {
            throw new IllegalArgumentException("Nama supplier maksimal 100 karakter.");
        }
        if (jumlahMasuk <= 0) {
            throw new IllegalArgumentException("Jumlah masuk harus lebih dari 0.");
        }
        if (hargaBeliSatuan == null || hargaBeliSatuan.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga beli satuan tidak boleh kosong atau negatif.");
        }

        SukuCadang sukuCadang = sukuCadangDao.findById(sukuCadangId)
            .orElseThrow(() -> new IllegalArgumentException("Suku cadang tidak ditemukan."));
        if (penggunaDao.findById(penggunaId).isEmpty()) {
            throw new IllegalArgumentException("Pengguna pencatat tidak ditemukan.");
        }

        BigDecimal hargaSatuan = hargaBeliSatuan.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalBeli = hargaSatuan.multiply(BigDecimal.valueOf(jumlahMasuk))
            .setScale(2, RoundingMode.HALF_UP);

        Restok restok = new Restok(
            0, validNo, sukuCadangId, penggunaId,
            LocalDateTime.now(), validSupplier, jumlahMasuk, hargaSatuan, totalBeli
        );

        Restok saved = restokDao.insert(restok);
        int stokBaru = sukuCadang.getStok() + jumlahMasuk;
        try {
            if (!sukuCadangDao.updateStok(sukuCadangId, stokBaru)) {
                throw new IllegalStateException("Gagal menambah stok suku cadang.");
            }
        } catch (RuntimeException e) {
            try {
                restokDao.delete(saved.getId());
            } catch (RuntimeException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        }
        return saved;
    }

    public void hapusRestok(int id) {
        Restok restok = getById(id);
        SukuCadang sukuCadang = sukuCadangDao.findById(restok.getSukuCadangId())
            .orElseThrow(() -> new IllegalStateException("Suku cadang terkait tidak ditemukan."));

        int stokLama = sukuCadang.getStok();
        if (stokLama < restok.getJumlahMasuk()) {
            throw new IllegalStateException(
                "Tidak dapat menghapus restok karena stok saat ini (" + stokLama
                + ") lebih kecil dari jumlah masuk (" + restok.getJumlahMasuk() + ")."
            );
        }

        int stokBaru = stokLama - restok.getJumlahMasuk();
        if (!sukuCadangDao.updateStok(sukuCadang.getId(), stokBaru)) {
            throw new IllegalStateException("Gagal mengurangi stok suku cadang.");
        }
        try {
            if (!restokDao.delete(id)) {
                throw new IllegalStateException("Gagal menghapus data restok.");
            }
        } catch (RuntimeException e) {
            try {
                sukuCadangDao.updateStok(sukuCadang.getId(), stokLama);
            } catch (RuntimeException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        }
    }

    public String generateNoRestok() {
        return "RST-" + LocalDateTime.now().format(NO_FORMAT);
    }
}